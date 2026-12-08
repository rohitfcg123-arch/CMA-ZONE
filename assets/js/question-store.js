(() => {
  const KEY='cmaZoneQuestionStoreV1';
  let remoteRows=[];
  function localRead(){try{return JSON.parse(localStorage.getItem(KEY)||'[]')}catch(e){return[]}}
  function read(){return localRead().concat(remoteRows)}
  function write(rows){localStorage.setItem(KEY,JSON.stringify(rows.filter(q=>!String(q.id||'').startsWith('SCM-P16-JUN2024-'))));window.dispatchEvent(new CustomEvent('cmaZoneQuestionsUpdated'))}
  function normalize(q,index,batchMeta){
    const options=q.options||q.choices||q.answers||[];
    const isMcq=Array.isArray(options)&&options.length>0;
    const source=String(q.source||q.questionType||q.type||'').toLowerCase();
    const isPyq=!!(batchMeta.attempt||q.attempt||q.paperAttempt||source.includes('pyq'));
    const questionType=isMcq?'mcq':'subjective';
    const surfaces=isMcq?(isPyq?['mcq-pyq','full-exam']:['mcq-bank','full-exam']):['subjective-pyq','full-exam'];
    return {...q,id:q.id||('Q-'+Date.now()+'-'+index+'-'+Math.random().toString(36).slice(2,8)),subject:q.subject||q.subjectName||batchMeta.subject,chapter:q.chapter||q.chapterName||(q.category&&q.category.chapter)||q.category?.chapterName||(q.metadata&&q.metadata.chapter)||q.metadata?.chapterName,attempt:q.attempt||q.paperAttempt||batchMeta.attempt||null,questionType,surfaces,source:isPyq?'PYQ':(questionType==='mcq'?'MCQ Bank':'Subjective PYQ'),publishedAt:q.publishedAt||new Date().toISOString()};
  }
  const PYQ_FILES=['data/pyq-scm-june-2024.json','data/pyq-scm-june-2026.json'];
  const ready=Promise.all(PYQ_FILES.map(url=>fetch(url,{cache:'no-store'}).then(r=>{if(!r.ok)throw new Error('PYQ data request failed: '+url+' ('+r.status+')');return r.json()}))).then(batches=>{remoteRows=batches.flatMap(d=>Array.isArray(d.questions)?d.questions:[]);window.dispatchEvent(new CustomEvent('cmaZoneQuestionsUpdated'));return remoteRows}).catch(err=>{console.warn('Published PYQ data could not be loaded',err);return[]});
  window.CMAZoneQuestionStore={KEY,read,write,normalize,ready,clear(){write([])},count(){return read().length}};
})();