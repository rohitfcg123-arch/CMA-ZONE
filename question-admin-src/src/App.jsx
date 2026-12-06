import { useEffect, useMemo, useState } from 'react';
import { onAuthStateChanged, signInWithPopup, signOut } from 'firebase/auth';
import { addDoc, collection, getDocs, serverTimestamp, setDoc, doc } from 'firebase/firestore';
import { auth, db, googleProvider } from './firebase';
import { BookOpen, Database, FilePlus2, LayoutDashboard, LogOut, Search, ShieldCheck, Upload, Menu, X } from 'lucide-react';

const ADMIN_EMAIL = 'rohit.fcg123@gmail.com';
const empty = { course: 'CMA Final', group: 'Group 3', subject: '', chapter: '', source: 'MCQ Bank', attempt: '', marks: '2', question: '', options: ['', '', '', ''], correct: 'A', explanation: '', modelAnswer: '' };
const subjects = {
  'CMA Foundation': { 'Foundation': ['Business Laws and Business Communication', 'Financial and Cost Accounting', 'Business Mathematics and Statistics', 'Business Economics and Management'] },
  'CMA Intermediate': {
    'Group 1': ['Business Laws and Ethics', 'Financial Accounting', 'Direct and Indirect Taxation', 'Cost Accounting'],
    'Group 2': ['Operations Management and Strategic Management', 'Corporate Accounting and Auditing', 'Financial Management and Business Data Analytics', 'Management Accounting']
  },
  'CMA Final': {
    'Group 3': ['Corporate and Economic Laws', 'Strategic Financial Management', 'Direct Tax Laws and International Taxation', 'Strategic Cost Management'],
    'Group 4': ['Cost and Management Audit', 'Corporate Financial Reporting', 'Strategic Performance Management and Business Valuation', 'Risk Management in Banking and Insurance', 'Entrepreneurship and Start-up']
  }
};
const groups = { 'CMA Foundation': ['Foundation'], 'CMA Intermediate': ['Group 1', 'Group 2'], 'CMA Final': ['Group 3', 'Group 4'] };

function App() {
  const [user, setUser] = useState(null);
  const [authLoading, setAuthLoading] = useState(true);
  const [page, setPage] = useState('dashboard');
  const [kind, setKind] = useState('mcq');
  const [form, setForm] = useState(empty);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');
  const [questions, setQuestions] = useState([]);
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState('all');
  const [mobileNav, setMobileNav] = useState(false);

  useEffect(() => onAuthStateChanged(auth, current => {
    setUser(current && current.email?.toLowerCase() === ADMIN_EMAIL ? current : null);
    setAuthLoading(false);
    if (current && current.email?.toLowerCase() !== ADMIN_EMAIL) signOut(auth);
  }), []);

  async function login() {
    setNotice('');
    try {
      const result = await signInWithPopup(auth, googleProvider);
      if (result.user.email?.toLowerCase() !== ADMIN_EMAIL) {
        await signOut(auth);
        setNotice('This Google account is not authorized for question administration.');
      }
    } catch (e) { setNotice(e.message); }
  }

  async function loadQuestions() {
    if (!user) return;
    try {
      const [mcq, subjective] = await Promise.all([
        getDocs(collection(db, 'mcqQuestions')),
        getDocs(collection(db, 'subjectiveQuestions'))
      ]);
      const rows = [
        ...mcq.docs.map(d => ({ id: d.id, kind: 'MCQ', ...d.data() })),
        ...subjective.docs.map(d => ({ id: d.id, kind: 'Subjective', ...d.data() }))
      ].sort((a,b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));
      setQuestions(rows);
    } catch (e) { setNotice('Could not load question banks: ' + e.message); }
  }

  useEffect(() => { if (user) loadQuestions(); }, [user]);

  const stats = useMemo(() => ({
    total: questions.length,
    mcq: questions.filter(q => q.kind === 'MCQ').length,
    subjective: questions.filter(q => q.kind === 'Subjective').length,
    drafts: questions.filter(q => q.status !== 'published').length
  }), [questions]);

  function update(key, value) { setForm(prev => ({ ...prev, [key]: value })); }
  function updateOption(i, value) { setForm(prev => ({ ...prev, options: prev.options.map((v,n) => n === i ? value : v) })); }

  async function saveQuestion(e) {
    e.preventDefault();
    if (!user) return;
    if (!form.subject || !form.chapter.trim() || !form.question.trim()) {
      setNotice('Course, subject, chapter and question text are required.'); return;
    }
    if (kind === 'mcq' && (form.options.some(o => !o.trim()) || !form.correct)) {
      setNotice('Fill all four options and select the correct option.'); return;
    }
    if (kind === 'subjective' && !form.modelAnswer.trim()) {
      setNotice('Add a model answer before saving a subjective question.'); return;
    }
    setBusy(true); setNotice('');
    try {
      const bank = kind === 'mcq' ? 'mcqQuestions' : 'subjectiveQuestions';
      const payload = {
        course: form.course, group: form.group, subject: form.subject, chapter: form.chapter.trim(),
        source: form.source, attempt: form.source === 'PYQ' ? form.attempt.trim() : '',
        marks: Number(form.marks) || 0, q: form.question.trim(), type: kind,
        status: 'draft', createdBy: user.uid, createdByEmail: user.email,
        createdAt: serverTimestamp(), updatedAt: serverTimestamp(), schemaVersion: 1
      };
      if (kind === 'mcq') payload.options = form.options.map((text, i) => ({ id: String.fromCharCode(65+i), text: text.trim() }));
      const created = await addDoc(collection(db, bank), payload);
      const answer = kind === 'mcq'
        ? { questionId: created.id, bank, correctOption: form.correct, explanation: form.explanation.trim(), createdAt: serverTimestamp() }
        : { questionId: created.id, bank, modelAnswer: form.modelAnswer.trim(), createdAt: serverTimestamp() };
      await setDoc(doc(db, 'questionAnswerKeys', created.id), answer);
      await addDoc(collection(db, 'questionAdminAudit'), {
        action: 'QUESTION_CREATED', questionId: created.id, bank, adminUid: user.uid,
        adminEmail: user.email, createdAt: serverTimestamp()
      });
      setNotice('Saved as draft. It is not published to students.');
      setForm({ ...empty, course: form.course, group: form.group, subject: form.subject });
      await loadQuestions();
    } catch (e) {
      setNotice('Save failed: ' + e.message + '. Check Firebase Authentication and Firestore rules.');
    } finally { setBusy(false); }
  }

  const filtered = questions.filter(q => {
    const matchesSearch = [q.q, q.subject, q.chapter, q.attempt].some(v => String(v || '').toLowerCase().includes(search.toLowerCase()));
    const matchesKind = filter === 'all' || q.kind.toLowerCase() === filter;
    return matchesSearch && matchesKind;
  });

  if (authLoading) return <div className="center-screen"><div className="loader" />Checking admin access…</div>;
  if (!user) return <main className="login-shell"><section className="login-card">
    <div className="brand-mark">CZ</div><p className="eyebrow">CMA ZONE · CONTENT MANAGEMENT</p>
    <h1>Question Admin</h1><p className="muted">A dedicated workspace for maintaining the central MCQ and Subjective question banks.</p>
    <button className="primary full" onClick={login}>Continue with Google</button>
    {notice && <p className="error">{notice}</p>}
    <div className="secure-note"><ShieldCheck size={16}/> Authorized administrator access only</div>
  </section></main>;

  const nav = [
    { id: 'dashboard', label: 'Overview', icon: LayoutDashboard },
    { id: 'add', label: 'Add question', icon: FilePlus2 },
    { id: 'bank', label: 'Question bank', icon: Database }
  ];
  return <div className="app-shell">
    <aside className={mobileNav ? 'sidebar open' : 'sidebar'}>
      <div className="side-brand"><div className="brand-mark small">CZ</div><div><b>CMA ZONE</b><span>QUESTION ADMIN</span></div><button className="icon-btn mobile-close" onClick={() => setMobileNav(false)}><X/></button></div>
      <div className="nav-caption">WORKSPACE</div>
      {nav.map(item => <button key={item.id} className={'nav-item ' + (page === item.id ? 'active' : '')} onClick={() => {setPage(item.id);setMobileNav(false);setNotice('');}}><item.icon size={18}/>{item.label}</button>)}
      <div className="sidebar-bottom"><div className="admin-chip"><div className="avatar">{user.email?.[0]?.toUpperCase()}</div><div><b>Administrator</b><span>{user.email}</span></div></div><button className="nav-item logout" onClick={() => signOut(auth)}><LogOut size={18}/>Sign out</button></div>
    </aside>
    {mobileNav && <div className="scrim" onClick={() => setMobileNav(false)} />}
    <main className="main-area">
      <header className="topbar"><button className="icon-btn mobile-menu" onClick={() => setMobileNav(true)}><Menu/></button><div><span className="eyebrow">CONTENT MANAGEMENT</span><h2>{page === 'dashboard' ? 'Overview' : page === 'add' ? 'Add a question' : 'Question bank'}</h2></div><div className="top-user"><span className="online-dot"/><span>Connected to CMA Zone</span></div></header>
      <div className="content">
        {notice && <div className={notice.includes('failed') || notice.includes('Could not') ? 'notice error' : 'notice'}>{notice}<button onClick={() => setNotice('')}>×</button></div>}
        {page === 'dashboard' && <><div className="welcome"><div><p className="eyebrow">ADMIN WORKSPACE</p><h1>Question bank overview</h1><p className="muted">Manage content once. Student practice and mock exams will draw from these central banks.</p></div><button className="primary" onClick={() => setPage('add')}><FilePlus2 size={17}/> Add question</button></div>
          <div className="stat-grid"><Stat icon={Database} label="Total questions" value={stats.total}/><Stat icon={BookOpen} label="MCQ bank" value={stats.mcq}/><Stat icon={FilePlus2} label="Subjective bank" value={stats.subjective}/><Stat icon={ShieldCheck} label="Drafts pending review" value={stats.drafts}/></div>
          <section className="panel"><div className="panel-head"><div><h3>Content workflow</h3><p className="muted">Questions are saved as drafts and are not student-visible.</p></div><span className="pill">Draft-first publishing</span></div><div className="workflow"><div><b>01</b><strong>Add question</strong><span>Enter course, paper, chapter and content.</span></div><div><b>02</b><strong>Review bank</strong><span>Verify question and answer key.</span></div><div><b>03</b><strong>Publish</strong><span>Publishing controls will be enabled after security rules are configured.</span></div></div></section>
          <section className="panel"><div className="panel-head"><div><h3>Recent questions</h3><p className="muted">Latest records from both central banks.</p></div><button className="text-btn" onClick={() => setPage('bank')}>View all →</button></div><QuestionRows rows={questions.slice(0,5)}/></section>
        </>}
        {page === 'add' && <><div className="page-intro"><h1>Create question</h1><p className="muted">Each submission creates one question in the relevant central bank.</p></div><div className="panel form-panel"><div className="type-switch"><button className={kind === 'mcq' ? 'selected' : ''} onClick={() => setKind('mcq')}>MCQ Question</button><button className={kind === 'subjective' ? 'selected' : ''} onClick={() => setKind('subjective')}>Subjective Question</button></div>
          <form onSubmit={saveQuestion}><div className="section-label">QUESTION CLASSIFICATION</div><div className="form-grid">
            <Field label="Course"><select value={form.course} onChange={e => {const c=e.target.value;update('course',c);update('group',groups[c][0]);update('subject','');}}>{Object.keys(subjects).map(s=><option key={s}>{s}</option>)}</select></Field>
            <Field label="Group / Level"><select value={form.group} onChange={e=>update('group',e.target.value)}>{groups[form.course].map(g=><option key={g}>{g}</option>)}</select></Field>
            <Field label="Subject"><select required value={form.subject} onChange={e=>update('subject',e.target.value)}><option value="">Select subject</option>{subjects[form.course][form.group].map(s=><option key={s}>{s}</option>)}</select></Field>
            <Field label="Chapter"><input required value={form.chapter} onChange={e=>update('chapter',e.target.value)} placeholder="Enter chapter name / number"/></Field>
            <Field label="Question source"><select value={form.source} onChange={e=>update('source',e.target.value)}><option>MCQ Bank</option><option>PYQ</option></select></Field>
            {form.source === 'PYQ' && <Field label="Exam attempt / year"><input value={form.attempt} onChange={e=>update('attempt',e.target.value)} placeholder="e.g. December 2025" required/></Field>}
            <Field label="Marks"><input type="number" min="0" step="0.5" value={form.marks} onChange={e=>update('marks',e.target.value)}/></Field>
          </div><div className="section-label spaced">QUESTION CONTENT</div><Field label="Question text"><textarea required rows="5" value={form.question} onChange={e=>update('question',e.target.value)} placeholder="Write the complete question here…"/></Field>
          {kind === 'mcq' ? <><div className="section-label spaced">ANSWER OPTIONS</div><div className="option-grid">{form.options.map((o,i)=><Field key={i} label={'Option '+String.fromCharCode(65+i)}><input value={o} onChange={e=>updateOption(i,e.target.value)} placeholder={'Enter option '+String.fromCharCode(65+i)} required/></Field>)}</div><Field label="Correct option"><select value={form.correct} onChange={e=>update('correct',e.target.value)}>{['A','B','C','D'].map(x=><option key={x}>{x}</option>)}</select></Field><Field label="Explanation (optional)"><textarea rows="3" value={form.explanation} onChange={e=>update('explanation',e.target.value)} placeholder="Explain why this option is correct…"/></Field></> : <Field label="Model answer"><textarea required rows="6" value={form.modelAnswer} onChange={e=>update('modelAnswer',e.target.value)} placeholder="Enter the model answer / answer key…"/></Field>}
          <div className="form-footer"><span className="muted"><ShieldCheck size={15}/> Saved as draft; answer key stored separately.</span><button className="primary" disabled={busy}><Upload size={17}/>{busy ? 'Saving…' : 'Save question'}</button></div></form></div></>}
        {page === 'bank' && <><div className="page-intro"><h1>Central question bank</h1><p className="muted">Browse questions from the MCQ and Subjective banks.</p></div><section className="panel"><div className="toolbar"><div className="searchbox"><Search size={17}/><input value={search} onChange={e=>setSearch(e.target.value)} placeholder="Search question, subject, chapter…"/></div><select value={filter} onChange={e=>setFilter(e.target.value)}><option value="all">All types</option><option value="mcq">MCQ</option><option value="subjective">Subjective</option></select><button className="secondary" onClick={loadQuestions}>Refresh</button></div><QuestionRows rows={filtered} emptyText="No matching questions found."/></section></>}
      </div>
    </main>
  </div>;
}

function Stat({icon:Icon,label,value}) { return <div className="stat-card"><div className="stat-icon"><Icon size={19}/></div><span>{label}</span><strong>{value}</strong></div>; }
function Field({label,children}) { return <label className="field"><span>{label}</span>{children}</label>; }
function QuestionRows({rows,emptyText='No questions uploaded yet.'}) {
  if (!rows.length) return <div className="empty"><Database size={24}/><b>{emptyText}</b><span>Newly uploaded questions will appear here.</span></div>;
  return <div className="question-list">{rows.map(q=><div className="question-row" key={q.id}><div className="q-type">{q.kind === 'MCQ' ? 'MCQ' : 'SUB'}</div><div className="q-info"><b>{q.q || 'Untitled question'}</b><span>{q.course} · {q.group} · {q.subject} · {q.chapter}</span></div><div className="q-meta"><span>{q.source || 'Bank'}</span><small>{q.status || 'draft'}</small></div></div>)}</div>;
}
export default App;
