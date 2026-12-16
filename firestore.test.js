const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("questions").where("status", "==", "published").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
});

test("User profile isolation and strict schema enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@example.com",
      displayName: "Bob",
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@example.com",
      displayName: "Bob",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: now,
    })
  );
});

test("Bookmarks, wrongQuestions, and attempts are strictly owner-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      userId: ALICE_UID,
      questionKey: "SCM-P16-JUN2024-01",
      subject: "Strategic Cost Management",
      chapter: "Introduction to Strategic Cost Management",
      questionNo: "1(i)",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wrongQuestions").doc("wr_1").set({
      userId: ALICE_UID,
      questionKey: "SCM-P16-JUN2024-02",
      subject: "Strategic Cost Management",
      chapter: "Quality Cost Management",
      questionNo: "1(ii)",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").set({
      userId: ALICE_UID,
      mode: "mcq",
      subject: "Strategic Cost Management",
      chapter: "All Chapters",
      source: "pyq",
      attemptName: "June 2024",
      totalQuestions: 15,
      answeredCount: 15,
      correctCount: 12,
      percentage: 80,
      reason: "manual",
      createdAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("attempts").get());
});

test("Questions: published readable by students, writes strictly admin-only, email spoofing blocked", async () => {
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();

  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: "rohit.fcg123@gmail.com",
    email_verified: false,
  }).firestore();

  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rohit.fcg123@gmail.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 2000);
  const validQuestion = {
    questionNo: "1(i)",
    course: "CMA Final",
    groupName: "Final Group 3",
    subject: "Strategic Cost Management",
    chapter: "Decision Making Techniques",
    source: "PYQ",
    attempt: "December 2024",
    marks: 2,
    question: "Sample question text",
    options: ["Opt A", "Opt B", "Opt C", "Opt D"],
    correctAnswer: 1,
    questionType: "mcq",
    surfaces: ["mcq-pyq", "full-exam"],
    status: "published",
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Student & unverified-email spoof cannot create questions
  await assertFails(studentDb.collection("questions").doc("q_1").set({ ...validQuestion, createdBy: ALICE_UID }));
  await assertFails(spoofedAdminDb.collection("questions").doc("q_1").set({ ...validQuestion, createdBy: "spoof_1" }));

  // Verified admin creates published and draft questions
  await assertSucceeds(adminDb.collection("questions").doc("q_pub").set(validQuestion));
  await assertSucceeds(
    adminDb.collection("questions").doc("q_draft").set({
      ...validQuestion,
      questionNo: "1(ii)",
      status: "draft",
    })
  );

  // Student filtered query for published succeeds; unfiltered list fails
  await assertSucceeds(studentDb.collection("questions").where("status", "==", "published").get());
  await assertFails(studentDb.collection("questions").get());
  await assertFails(studentDb.collection("questions").doc("q_draft").get());

  // Admin can list all and update question
  await assertSucceeds(adminDb.collection("questions").get());
  await assertSucceeds(
    adminDb.collection("questions").doc("q_draft").update({
      status: "published",
      marks: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Exam targets and revision tasks are strictly private, validated, and owner-mutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 10000);

  const validTarget = {
    userId: ALICE_UID,
    examTitle: "CMA Final – Dec 2026",
    examDateIso: "2026-12-25",
    targetAttempt: "Group 3 & 4",
    targetTotalMarks: 400,
    group3TargetMarks: 200,
    group4TargetMarks: 200,
    focusAreas: "Complete SFM, Revise SCM",
    dailyStudyHours: 4,
    createdAt: created,
    updatedAt: created,
  };

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("examTargets").doc("current").set(validTarget)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examTargets").doc("current").set(validTarget)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examTargets").doc("current").update({
      targetTotalMarks: 440,
      dailyStudyHours: 6,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user access & out-of-range marks denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("examTargets").doc("current").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("examTargets").doc("current").update({
      targetTotalMarks: 950,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Revision tasks CRUD
  const taskRef = aliceDb.collection("users").doc(ALICE_UID).collection("revisionTasks").doc("task_1");
  await assertSucceeds(
    taskRef.set({
      userId: ALICE_UID,
      title: "SFM – Capital Budgeting Revision",
      subject: "Strategic Financial Management",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    taskRef.update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("revisionTasks").get()
  );

  // Cross-user read/update/delete denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("revisionTasks").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("revisionTasks").doc("task_1").delete()
  );
  await assertSucceeds(taskRef.delete());
});

test("Profile exam session, notificationPrefs, immutable exam history, and ICMAI records isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Update exam session & notification preferences on profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      examLevel: "CMA Final",
      examSession: "June",
      examYear: 2027,
      selectedGroup: "Group 3 & Group 4",
      selectedGroupKey: "final3",
      selectedGroupKeys: ["final3", "final4"],
      selectedExamTitle: "CMA Final – Jun 2027",
      selectedExamDateIso: "2027-06-11",
      onboardingCompleted: true,
      notificationPrefs: {
        examCountdownReminders: true,
        bookmarkedQuestionRevision: false,
        wrongAnswerRevision: true,
        weakSubjectChapterAlerts: true,
        dailyStudyReminders: false,
      },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid selectedGroupKeys rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedGroupKeys: ["invalid_group"],
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Invalid exam session rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      examSession: "March",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Permanent enriched attempt cannot be overwritten
  const attRef = aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_hist_1");
  await assertSucceeds(
    attRef.set({
      userId: ALICE_UID,
      mode: "mcq",
      subject: "Strategic Cost Management",
      chapter: "All Chapters",
      source: "pyq",
      attemptName: "June 2024",
      totalQuestions: 15,
      answeredCount: 15,
      correctCount: 13,
      percentage: 87,
      reason: "manual",
      examDateIso: "2026-12-16",
      examSession: "June 2024",
      paperCode: "Paper 16",
      testType: "PYQ",
      marksObtained: 26,
      maxMarks: 30,
      timeTakenSeconds: 740,
      resultStatus: "Evaluated",
      reviewItems: [{ questionNo: "1(i)", isCorrect: true }],
      createdAt: created,
    })
  );
  await assertFails(attRef.update({ percentage: 100 }));

  // Official ICMAI Exam Records CRUD + validation + isolation
  const icmaiRef = aliceDb.collection("users").doc(ALICE_UID).collection("icmaiExamRecords").doc("icmai_1");
  await assertSucceeds(
    icmaiRef.set({
      userId: ALICE_UID,
      examLevel: "CMA Final",
      examSession: "June",
      examYear: 2026,
      groupName: "Final Group 3",
      paperCode: "Paper 16",
      subject: "Strategic Cost Management",
      marksObtained: 68,
      maxMarks: 100,
      resultStatus: "Exemption",
      examDateIso: "2026-06-15",
      remarks: "Cleared with exemption",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Marks exceeding maxMarks rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("icmaiExamRecords").doc("icmai_bad").set({
      userId: ALICE_UID,
      examLevel: "CMA Final",
      examSession: "June",
      examYear: 2026,
      groupName: "Final Group 3",
      paperCode: "Paper 16",
      subject: "Strategic Cost Management",
      marksObtained: 120,
      maxMarks: 100,
      resultStatus: "Passed",
      examDateIso: "2026-06-15",
      remarks: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("icmaiExamRecords").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("icmaiExamRecords").doc("icmai_1").delete());
  await assertSucceeds(icmaiRef.delete());
});
