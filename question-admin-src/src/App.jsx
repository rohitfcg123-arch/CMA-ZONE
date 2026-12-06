import { useEffect, useMemo, useRef, useState } from 'react';
import * as XLSX from 'xlsx';
import { onAuthStateChanged, signInWithPopup, signOut } from 'firebase/auth';
import { addDoc, collection, getDocs, serverTimestamp, setDoc, doc } from 'firebase/firestore';
import { auth, db, googleProvider } from './firebase';
import { BookOpen, Database, FilePlus2, LayoutDashboard, LogOut, Search, ShieldCheck, Upload, Menu, X, Bold, Italic, Underline, Superscript, Subscript, List, ListOrdered, Table2, AlignLeft, AlignCenter, AlignRight, Undo2, Redo2, Eraser, Download, FileSpreadsheet } from 'lucide-react';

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
  const [importKind, setImportKind] = useState('mcq');
  const [previewRows, setPreviewRows] = useState([]);
  const [importErrors, setImportErrors] = useState([]);
  const [importBusy, setImportBusy] = useState(false);
  const fileRef = useRef(null);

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

  function downloadTemplate(format, type) {
    const headers = ['kind','course','group','subject','chapter','source','attempt','marks','question','optionA','optionB','optionC','optionD','correctOption','explanation','modelAnswer'];
    const example = type === 'mcq'
      ? ['mcq','CMA Final','Group 3','Strategic Financial Management','Security Analysis','PYQ','December 2025',2,'A sample MCQ question?','Option A','Option B','Option C','Option D','B','Sample explanation','']
      : ['subjective','CMA Final','Group 3','Strategic Financial Management','Bond Valuation','PYQ','December 2025',8,'A sample descriptive question.','','','','','','','Write the model answer here.'];
    const rows = [headers, example];
    const base = `cma-zone-${type}-questions-template`;
    if (format === 'json') {
      const obj = Object.fromEntries(headers.map((h,i)=>[h,example[i]]));
      const blob = new Blob([JSON.stringify([obj],null,2)],{type:'application/json'}); saveBlob(blob,`${base}.json`);
    } else if (format === 'csv') {
      const csv = rows.map(row=>row.map(v=>'"'+String(v ?? '').replaceAll('"','""')+'"').join(',')).join('\\r\\n');
      saveBlob(new Blob([csv],{type:'text/csv;charset=utf-8'}),`${base}.csv`);
    } else {
      const wb = XLSX.utils.book_new();
      XLSX.utils.book_append_sheet(wb,XLSX.utils.aoa_to_sheet(rows),type === 'mcq' ? 'MCQ Questions' : 'Subjective Questions');
      XLSX.writeFile(wb,`${base}.xlsx`);
    }
  }

  function saveBlob(blob, name) { const url=URL.createObjectURL(blob); const link=document.createElement('a'); link.href=url; link.download=name; link.click(); URL.revokeObjectURL(url); }

  async function readImportFile(file) {
    setPreviewRows([]); setImportErrors([]);
    try {
      let rows;
      if (file.name.toLowerCase().endsWith('.json')) rows = JSON.parse(await file.text());
      else { const wb = XLSX.read(await file.arrayBuffer(),{type:'array'}); rows = XLSX.utils.sheet_to_json(wb.Sheets[wb.SheetNames[0]],{defval:''}); }
      if (!Array.isArray(rows)) throw new Error('JSON must contain an array of question objects.');
      const normalized = rows.map((r,i)=>({ ...r, _row:i+2, kind:String(r.kind || importKind).toLowerCase().includes('subject') ? 'subjective' : 'mcq' }));
      const errors=[];
      normalized.forEach((r,i)=>{
        if (!r.course || !r.group || !r.subject || !r.chapter || !r.question) errors.push(`Row ${r._row}: course, group, subject, chapter and question are required.`);
        if (r.kind === 'mcq' && (!r.optionA || !r.optionB || !r.optionC || !r.optionD || !['A','B','C','D'].includes(String(r.correctOption).toUpperCase()))) errors.push(`Row ${r._row}: MCQ needs optionA–optionD and correctOption A/B/C/D.`);
        if (r.kind === 'subjective' && !r.modelAnswer) errors.push(`Row ${r._row}: subjective question needs modelAnswer.`);
      });
      setPreviewRows(normalized); setImportErrors(errors);
    } catch(e) { setImportErrors([`Could not read file: ${e.message}`]); }
  }

  async function importQuestions() {
    if (!user || !previewRows.length || importErrors.length) return;
    setImportBusy(true); setNotice('');
    try {
      for (const r of previewRows) {
        const kind = r.kind;
        const bank = kind === 'mcq' ? 'mcqQuestions' : 'subjectiveQuestions';
        const payload = {course:r.course,group:r.group,subject:r.subject,chapter:String(r.chapter),source:r.source || 'MCQ Bank',attempt:r.source === 'PYQ' ? String(r.attempt || '') : '',marks:Number(r.marks)||0,q:String(r.question),type:kind,status:'draft',createdBy:user.uid,createdByEmail:user.email,createdAt:serverTimestamp(),updatedAt:serverTimestamp(),schemaVersion:1};
        if (kind === 'mcq') payload.options = ['A','B','C','D'].map(k=>({id:k,text:String(r['option'+k])}));
        const created = await addDoc(collection(db,bank),payload);
        const answer = kind === 'mcq' ? {questionId:created.id,bank,correctOption:String(r.correctOption).toUpperCase(),explanation:String(r.explanation || ''),createdAt:serverTimestamp()} : {questionId:created.id,bank,modelAnswer:String(r.modelAnswer),createdAt:serverTimestamp()};
        await setDoc(doc(db,'questionAnswerKeys',created.id),answer);
        await addDoc(collection(db,'questionAdminAudit'),{action:'QUESTION_BULK_IMPORTED',questionId:created.id,bank,adminUid:user.uid,adminEmail:user.email,createdAt:serverTimestamp()});
      }
      setNotice(`${previewRows.length} questions imported as drafts.`); setPreviewRows([]); setImportErrors([]); if(fileRef.current) fileRef.current.value=''; await loadQuestions();
    } catch(e) { setNotice('Bulk import stopped: '+e.message+'. Some earlier rows may already have been saved; check the bank before retrying.'); await loadQuestions(); }
    finally { setImportBusy(false); }
  }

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
        {page === 'add' && <><div className="page-intro"><h1>Create question</h1><p className="muted">Add one question manually or import a prepared batch.</p></div><section className="panel import-panel"><div className="panel-head"><div><h3>Bulk upload questions</h3><p className="muted">Supported formats: JSON, CSV and Excel (.xlsx). Download a sample first.</p></div><FileSpreadsheet size={22}/></div><div className="import-controls"><label className="field"><span>Template type</span><select value={importKind} onChange={e=>setImportKind(e.target.value)}><option value="mcq">MCQ questions</option><option value="subjective">Subjective questions</option></select></label><div className="template-buttons"><button type="button" className="secondary" onClick={()=>downloadTemplate('json',importKind)}><Download size={15}/> JSON sample</button><button type="button" className="secondary" onClick={()=>downloadTemplate('csv',importKind)}><Download size={15}/> CSV sample</button><button type="button" className="secondary" onClick={()=>downloadTemplate('xlsx',importKind)}><Download size={15}/> Excel sample</button></div></div><div className="upload-drop"><input ref={fileRef} type="file" accept=".json,.csv,.xlsx" onChange={e=>e.target.files?.[0] && readImportFile(e.target.files[0])}/><span>Choose a JSON, CSV or XLSX file. The first worksheet is read for Excel files.</span></div>{importErrors.length>0 && <div className="import-errors">{importErrors.map((x,i)=><div key={i}>{x}</div>)}</div>}{previewRows.length>0 && <><p className="muted">Preview: {previewRows.length} records · {previewRows.filter(r=>r.kind==='mcq').length} MCQ · {previewRows.filter(r=>r.kind==='subjective').length} subjective</p><div className="import-preview">{previewRows.slice(0,5).map(r=><div key={r._row}>Row {r._row}: <b>{r.kind.toUpperCase()}</b> — {String(r.question).slice(0,120)}</div>)}</div><button type="button" className="primary" disabled={importBusy || importErrors.length>0} onClick={importQuestions}><Upload size={16}/>{importBusy?'Importing…':`Import ${previewRows.length} questions as drafts`}</button></>}</section><div className="panel form-panel"><div className="type-switch"><button className={kind === 'mcq' ? 'selected' : ''} onClick={() => setKind('mcq')}>MCQ Question</button><button className={kind === 'subjective' ? 'selected' : ''} onClick={() => setKind('subjective')}>Subjective Question</button></div>
          <form onSubmit={saveQuestion}><div className="section-label">QUESTION CLASSIFICATION</div><div className="form-grid">
            <Field label="Course"><select value={form.course} onChange={e => {const c=e.target.value;update('course',c);update('group',groups[c][0]);update('subject','');}}>{Object.keys(subjects).map(s=><option key={s}>{s}</option>)}</select></Field>
            <Field label="Group / Level"><select value={form.group} onChange={e=>update('group',e.target.value)}>{groups[form.course].map(g=><option key={g}>{g}</option>)}</select></Field>
            <Field label="Subject"><select required value={form.subject} onChange={e=>update('subject',e.target.value)}><option value="">Select subject</option>{subjects[form.course][form.group].map(s=><option key={s}>{s}</option>)}</select></Field>
            <Field label="Chapter"><input required value={form.chapter} onChange={e=>update('chapter',e.target.value)} placeholder="Enter chapter name / number"/></Field>
            <Field label="Question source"><select value={form.source} onChange={e=>update('source',e.target.value)}><option>MCQ Bank</option><option>PYQ</option></select></Field>
            {form.source === 'PYQ' && <Field label="Exam attempt / year"><input value={form.attempt} onChange={e=>update('attempt',e.target.value)} placeholder="e.g. December 2025" required/></Field>}
            <Field label="Marks"><input type="number" min="0" step="0.5" value={form.marks} onChange={e=>update('marks',e.target.value)}/></Field>
          </div><div className="section-label spaced">QUESTION CONTENT</div><Field label="Question text"><RichEditor value={form.question} onChange={v=>update('question',v)} placeholder="Write the complete question here…"/></Field>
          {kind === 'mcq' ? <><div className="section-label spaced">ANSWER OPTIONS</div><div className="option-grid">{form.options.map((o,i)=><Field key={i} label={'Option '+String.fromCharCode(65+i)}><input value={o} onChange={e=>updateOption(i,e.target.value)} placeholder={'Enter option '+String.fromCharCode(65+i)} required/></Field>)}</div><Field label="Correct option"><select value={form.correct} onChange={e=>update('correct',e.target.value)}>{['A','B','C','D'].map(x=><option key={x}>{x}</option>)}</select></Field><Field label="Explanation (optional)"><RichEditor value={form.explanation} onChange={v=>update('explanation',v)} placeholder="Explain why this option is correct…"/></Field></> : <Field label="Model answer"><RichEditor value={form.modelAnswer} onChange={v=>update('modelAnswer',v)} placeholder="Enter the model answer / answer key…"/></Field>}
          <div className="form-footer"><span className="muted"><ShieldCheck size={15}/> Saved as draft; answer key stored separately.</span><button className="primary" disabled={busy}><Upload size={17}/>{busy ? 'Saving…' : 'Save question'}</button></div></form></div></>}
        {page === 'bank' && <><div className="page-intro"><h1>Central question bank</h1><p className="muted">Browse questions from the MCQ and Subjective banks.</p></div><section className="panel"><div className="toolbar"><div className="searchbox"><Search size={17}/><input value={search} onChange={e=>setSearch(e.target.value)} placeholder="Search question, subject, chapter…"/></div><select value={filter} onChange={e=>setFilter(e.target.value)}><option value="all">All types</option><option value="mcq">MCQ</option><option value="subjective">Subjective</option></select><button className="secondary" onClick={loadQuestions}>Refresh</button></div><QuestionRows rows={filtered} emptyText="No matching questions found."/></section></>}
      </div>
    </main>
  </div>;
}

function RichEditor({value,onChange,placeholder}) {
  const editor=useRef(null);
  useEffect(()=>{if(editor.current && editor.current.innerHTML!==value) editor.current.innerHTML=value || '';},[value]);
  function command(cmd,arg=null){editor.current?.focus();document.execCommand(cmd,false,arg);onChange(editor.current?.innerHTML || '');}
  function insertTable(){const html='<table border="1"><tbody><tr><th>Heading 1</th><th>Heading 2</th></tr><tr><td>Value</td><td>Value</td></tr></tbody></table><p></p>';command('insertHTML',html);}
  function selectedCell(){const selection=window.getSelection();const node=selection?.anchorNode;const el=node?.nodeType===1?node:node?.parentElement;return el?.closest?.('td,th') || null;}
  function editTable(action){const cell=selectedCell();const table=cell?.closest('table');if(!cell||!table){onChange(editor.current?.innerHTML||'');return;}const row=cell.parentElement;const cellIndex=Array.from(row.children).indexOf(cell);const rows=Array.from(table.rows);if(action==='add-row'){const newRow=row.cloneNode(true);Array.from(newRow.cells).forEach(x=>x.innerHTML='');row.parentElement.insertBefore(newRow,row.nextSibling);newRow.cells[Math.min(cellIndex,newRow.cells.length-1)]?.focus?.();}if(action==='add-column'){rows.forEach((r)=>{const newCell=document.createElement(r.cells[cellIndex]?.tagName==='TH'?'th':'td');newCell.innerHTML='';const reference=r.cells[cellIndex];if(reference)r.insertBefore(newCell,reference.nextSibling);else r.appendChild(newCell);});}if(action==='delete-row'){if(rows.length===1){table.remove();}else row.remove();}if(action==='delete-column'){if(row.cells.length===1){table.remove();}else rows.forEach(r=>r.cells[cellIndex]?.remove());}if(action==='delete-table')table.remove();onChange(editor.current?.innerHTML||'');}
  const keepSelection=e=>e.preventDefault();
  return <div className="rich-editor"><div className="editor-toolbar">
    <button type="button" title="Bold" onClick={()=>command('bold')}><Bold size={15}/></button><button type="button" title="Italic" onClick={()=>command('italic')}><Italic size={15}/></button><button type="button" title="Underline" onClick={()=>command('underline')}><Underline size={15}/></button><button type="button" title="Superscript" onClick={()=>command('superscript')}><Superscript size={15}/></button><button type="button" title="Subscript" onClick={()=>command('subscript')}><Subscript size={15}/></button><i/><button type="button" title="Bulleted list" onClick={()=>command('insertUnorderedList')}><List size={15}/></button><button type="button" title="Numbered list" onClick={()=>command('insertOrderedList')}><ListOrdered size={15}/></button><button type="button" title="Insert table" onMouseDown={keepSelection} onClick={insertTable}><Table2 size={15}/></button><button type="button" title="Add row (place cursor inside a table first)" onMouseDown={keepSelection} onClick={()=>editTable('add-row')}>+ Row</button><button type="button" title="Add column" onMouseDown={keepSelection} onClick={()=>editTable('add-column')}>+ Col</button><button type="button" title="Remove current row" onMouseDown={keepSelection} onClick={()=>editTable('delete-row')}>− Row</button><button type="button" title="Remove current column" onMouseDown={keepSelection} onClick={()=>editTable('delete-column')}>− Col</button><button type="button" title="Delete entire table" onMouseDown={keepSelection} onClick={()=>editTable('delete-table')}>Delete table</button><i/><button type="button" title="Align left" onClick={()=>command('justifyLeft')}><AlignLeft size={15}/></button><button type="button" title="Center" onClick={()=>command('justifyCenter')}><AlignCenter size={15}/></button><button type="button" title="Align right" onClick={()=>command('justifyRight')}><AlignRight size={15}/></button><i/><button type="button" title="Undo" onClick={()=>command('undo')}><Undo2 size={15}/></button><button type="button" title="Redo" onClick={()=>command('redo')}><Redo2 size={15}/></button><button type="button" title="Clear formatting" onClick={()=>command('removeFormat')}><Eraser size={15}/></button><select aria-label="Insert symbol" defaultValue="" onChange={e=>{if(e.target.value)command('insertText',e.target.value);e.target.value='';}}><option value="">Ω Symbols</option>{['₹','%','±','×','÷','≠','≤','≥','∞','∑','√','π','Δ','α','β','θ','∴','∵','→','←','°'].map(s=><option key={s} value={s}>{s}</option>)}</select></div>
    <div ref={editor} className="rich-edit-area" contentEditable suppressContentEditableWarning data-placeholder={placeholder} onInput={e=>onChange(e.currentTarget.innerHTML)} />
  </div>;
}
function Stat({icon:Icon,label,value}) { return <div className="stat-card"><div className="stat-icon"><Icon size={19}/></div><span>{label}</span><strong>{value}</strong></div>; }
function Field({label,children}) { return <label className="field"><span>{label}</span>{children}</label>; }
function QuestionRows({rows,emptyText='No questions uploaded yet.'}) {
  if (!rows.length) return <div className="empty"><Database size={24}/><b>{emptyText}</b><span>Newly uploaded questions will appear here.</span></div>;
  return <div className="question-list">{rows.map(q=><div className="question-row" key={q.id}><div className="q-type">{q.kind === 'MCQ' ? 'MCQ' : 'SUB'}</div><div className="q-info"><b>{q.q || 'Untitled question'}</b><span>{q.course} · {q.group} · {q.subject} · {q.chapter}</span></div><div className="q-meta"><span>{q.source || 'Bank'}</span><small>{q.status || 'draft'}</small></div></div>)}</div>;
}
export default App;
