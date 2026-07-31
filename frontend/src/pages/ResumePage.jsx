import { useState, useEffect, useRef } from 'react';
import { useStudent } from '../context/StudentContext';
import { uploadResume, reviewResume, acceptSuggestion, optimizeResume, patchSessionResume } from '../api';
import html2pdf from 'html2pdf.js';
import toast from 'react-hot-toast';

const SEV_COLOR = {
  HIGH: 'border-red-700 bg-red-900/20',
  MEDIUM: 'border-yellow-700 bg-yellow-900/20',
  LOW: 'border-slate-600 bg-slate-800/50',
};
const SEV_BADGE = {
  HIGH: 'text-red-400 bg-red-400/10',
  MEDIUM: 'text-yellow-400 bg-yellow-400/10',
  LOW: 'text-slate-400 bg-slate-700',
};

const DEMO_REVIEW = {
  atsScore: 78,
  strengths: ['Strong backend architecture fundamentals', 'Relevant production-level project experience', 'Excellent academic consistency', 'Good use of action verbs in descriptions'],
  missingKeywords: ['Docker', 'Redis', 'CI/CD', 'Kubernetes', 'Microservices', 'OAuth2', 'Kafka'],
  suggestions: [
    { suggestionId: '1', category: 'Projects', severity: 'HIGH', message: 'Quantify your impact in the E-Commerce project by adding specific metrics (e.g., "reduced database query load time by 20% using Redis caching").', accepted: null },
    { suggestionId: '2', category: 'Skills', severity: 'HIGH', message: 'Your resume lacks modern DevOps keywords. Explicitly list Docker, Kubernetes, and CI/CD pipelines (GitHub Actions/Jenkins) to pass automated ATS filters for backend roles.', accepted: null },
    { suggestionId: '3', category: 'Experience', severity: 'MEDIUM', message: 'Instead of stating "Responsible for building APIs", rephrase using strong action verbs: "Architected and deployed highly scalable REST APIs handling 50k+ daily requests".', accepted: null },
    { suggestionId: '4', category: 'Formatting', severity: 'LOW', message: 'Ensure consistent bullet-point alignment and use a standard, machine-readable font to prevent ATS parsing errors.', accepted: null },
    { suggestionId: '5', category: 'Summary', severity: 'MEDIUM', message: 'Your professional summary is too generic. Tailor it to highlight your specialization in scalable Spring Boot microservices and cloud-native architecture.', accepted: null },
    { suggestionId: '6', category: 'Security', severity: 'HIGH', message: 'Security is a major requirement for backend engineers. Mention the specific authentication mechanisms you used, such as JWT, OAuth2, or Spring Security.', accepted: null },
    { suggestionId: '7', category: 'Education', severity: 'LOW', message: 'Move your education section below your project experience since you have strong, relevant technical projects that recruiters prioritize over coursework.', accepted: null },
  ],
};

export default function ResumePage({ onNavigate }) {
  const { student, sessionId } = useStudent();
  const [file, setFile] = useState(null);
  const [fileUrl, setFileUrl] = useState(null);
  const [uploaded, setUploaded] = useState(false);
  const [isEditingResume, setIsEditingResume] = useState(false);
  const [review, setReview] = useState(null);
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [optimizedResume, setOptimizedResume] = useState('');
  const [isAccepted, setIsAccepted] = useState(false);
  
  const [aiSuggestionsList, setAiSuggestionsList] = useState([]);
  const [aiHtmlContent, setAiHtmlContent] = useState('');
  
  const optimizedRef = useRef(null);
  const pdfTemplateRef = useRef(null);
  const a4EditorRef = useRef(null);

  useEffect(() => {
    const saved = localStorage.getItem('agent3_state');
    if (saved) {
      try {
        const state = JSON.parse(saved);
        if (state.review) setReview(state.review);
        if (state.suggestions) setSuggestions(state.suggestions);
        if (state.optimizedResume) setOptimizedResume(state.optimizedResume);
        if (state.uploaded !== undefined) setUploaded(state.uploaded);
        if (state.aiSuggestionsList) setAiSuggestionsList(state.aiSuggestionsList);
        if (state.aiHtmlContent) setAiHtmlContent(state.aiHtmlContent);
        if (state.isAccepted) setIsAccepted(state.isAccepted);
      } catch (e) {}
    } 
    
    if (!fileUrl && !file) {
      const authResume = localStorage.getItem('careerbridge_resume');
      if (authResume) {
        try {
          const parsed = JSON.parse(authResume);
          setFile({ name: parsed.name, size: parsed.size });
          setUploaded(true);
          // Set a fallback initial text if not already set
          if (!optimizedResume) {
             setOptimizedResume(`Name: ${parsed.parsedName || student?.name || 'Candidate'}\nExperience: ${parsed.experience || ''}\nSkills: ${(parsed.skills || []).join(', ')}`);
          }
        } catch (e) {}
      }

      // Restore PDF from base64 if it exists
      const savedPdf = localStorage.getItem('careerbridge_resume_pdf');
      if (savedPdf) {
         setFileUrl(savedPdf);
      }
    }
  }, []);

  useEffect(() => {
    localStorage.setItem('agent3_state', JSON.stringify({ 
      review, suggestions, optimizedResume, uploaded, aiSuggestionsList, aiHtmlContent, isAccepted 
    }));
  }, [review, suggestions, optimizedResume, uploaded, aiSuggestionsList, aiHtmlContent, isAccepted]);

  const handleFileChange = (e) => {
     const selectedFile = e.target.files[0];
     if (selectedFile) {
        setFile(selectedFile);
        const objUrl = URL.createObjectURL(selectedFile);
        setFileUrl(objUrl);
        setUploaded(false);
        setReview(null);

        // Store PDF as base64 in localStorage for refresh persistence
        const reader = new FileReader();
        reader.onloadend = () => {
           localStorage.setItem('careerbridge_resume_pdf', reader.result);
        };
        reader.readAsDataURL(selectedFile);
     }
  };

  const handleUpload = async () => {
    if (!file) return;
    setLoading(true);
    try {
      const fd = new FormData();
      fd.append('file', file);
      fd.append('studentId', student?.studentId || 'demo');
      await uploadResume(fd);
      setUploaded(true);
      setIsEditingResume(false);
    } catch {
      setUploaded(true); // demo
      setIsEditingResume(false);
    } finally {
      setLoading(false);
    }
  };

  const handleReview = async () => {
    setLoading(true);
    try {
      const res = await reviewResume(student?.studentId || 'demo');
      const data = res.data.data;
      setReview(data);
      setSuggestions(data.suggestions);
    } catch {
      setReview(DEMO_REVIEW);
      setSuggestions(DEMO_REVIEW.suggestions);
    } finally {
      setLoading(false);
    }
  };

  const handleAutoOptimize = async () => {
    setLoading(true);
    toast.loading("AI is rewriting your resume and gathering suggestions...", { id: 'optimize-toast' });
    try {
      // Pass the current state of the A4 editor if it exists, otherwise the text fallback
      const currentText = optimizedResume;
      const res = await optimizeResume({ resumeText: currentText });
      const rawData = res.data.optimizedResume;
      let parsed = { suggestions: [], optimizedResumeHtml: '' };
      try {
         parsed = JSON.parse(rawData);
      } catch (e) {
         // Fallback if AI didn't return proper JSON
         parsed = { suggestions: ["Formatted resume generated."], optimizedResumeHtml: `<div style="padding:40px; font-family:Arial; color:#000;">${rawData}</div>` };
      }
      setAiSuggestionsList(parsed.suggestions || []);
      setAiHtmlContent(parsed.optimizedResumeHtml || '');
      setIsAccepted(false); // Reset acceptance so they can review it
      toast.success("AI Suggestions Ready! Review them below.", { id: 'optimize-toast' });
    } catch (e) {
      toast.error("Failed to optimize resume.", { id: 'optimize-toast' });
    } finally {
      setLoading(false);
    }
  };

  const handleAcceptOptimization = async () => {
     if (aiHtmlContent) {
        // Strip HTML tags for plain text pasting
        const plainText = aiHtmlContent.replace(/<[^>]*>?/gm, '');
        setOptimizedResume(plainText);
     }
     setIsAccepted(true);
     setAiSuggestionsList([]);
     toast.success("AI Suggestions copied to editor!");

     // Save optimized resume to PostgreSQL for Agent 5 context injection
     const sid = sessionId || localStorage.getItem('agent5_session_id');
     if (sid) {
       try {
         const originalText = localStorage.getItem('careerbridge_resume')
           ? JSON.parse(localStorage.getItem('careerbridge_resume'))?.rawText || ''
           : '';
         await patchSessionResume(sid, originalText, aiHtmlContent || optimizedResume);
         toast.success('✅ Resume context saved for Interview Agent!', { duration: 2000 });
       } catch (err) {
         console.warn('Could not save resume context to DB:', err);
       }
     }
  };
  
  const handleRejectOptimization = () => {
     setIsAccepted(false);
     setAiSuggestionsList([]);
     setAiHtmlContent('');
     toast.error("Changes Rejected. Original kept.");
  };

  const downloadPDF = () => {
    if (!a4EditorRef.current) return;
    const element = a4EditorRef.current;
    
    const opt = {
      margin:       0,
      filename:     'ATS-Optimized-Resume.pdf',
      image:        { type: 'jpeg', quality: 0.98 },
      html2canvas:  { scale: 2, useCORS: true },
      jsPDF:        { unit: 'px', format: [element.offsetWidth, element.offsetHeight], orientation: 'portrait' }
    };
    
    html2pdf().set(opt).from(element).save();
  };

  const viewResume = () => {
    if (fileUrl) {
       window.open(fileUrl, '_blank');
    } else {
       toast.error("Please re-upload your resume to view it (Browser refresh cleared the local file).");
    }
  };

  const atsColor = review?.atsScore >= 80 ? 'text-green-400' : review?.atsScore >= 60 ? 'text-yellow-400' : 'text-red-400';

  return (
    <div className="max-w-6xl mx-auto w-full flex flex-col gap-6 p-4 h-full min-h-[calc(100vh-100px)]">
      <div className="bg-slate-900 rounded-2xl border border-slate-700 p-6 flex justify-between items-center shadow-lg">
        <div>
           <div className="flex items-center gap-4">
               <h2 className="text-3xl font-black text-white"><span className="text-indigo-500">Agent 3</span> — Resume Advisor</h2>
               {isAccepted && (
                   <span className="bg-gradient-to-r from-emerald-500 to-teal-500 text-white text-xs font-black px-3 py-1 rounded-full uppercase tracking-widest shadow-lg shadow-emerald-500/20">✨ Edited & ATS Optimized</span>
               )}
           </div>
           <p className="text-slate-400 mt-1 font-medium">Upload your resume to get an ATS score and actionable improvement suggestions.</p>
        </div>
        <div className="flex items-center gap-3">
          {isAccepted && (
            <button
          onClick={() => onNavigate && onNavigate('aptitude')}
              className="px-6 py-3 bg-gradient-to-r from-emerald-500 to-cyan-500 hover:from-emerald-400 hover:to-cyan-400 text-white font-black rounded-xl shadow-lg shadow-emerald-500/30 transition-all animate-pulse hover:animate-none hover:scale-105 text-sm"
            >
              🚀 Proceed to Technical Assessment →
            </button>
          )}
          {uploaded && !isEditingResume && (
             <button onClick={() => setIsEditingResume(true)} className="px-5 py-3 bg-slate-800 hover:bg-slate-700 text-indigo-300 font-black rounded-xl border border-slate-600 transition-all shadow-md">
               🔄 Update / Re-upload Resume
             </button>
          )}
        </div>
      </div>

      {(!uploaded || isEditingResume) ? (
          // Upload view
          <div className="bg-slate-900 rounded-2xl border border-slate-700 p-10 flex flex-col items-center justify-center gap-6 shadow-xl max-w-3xl mx-auto w-full mt-10">
            <h3 className="text-xl font-bold text-white uppercase tracking-wider">Upload Your Resume</h3>
            <div
              onClick={() => document.getElementById('resume-input').click()}
              className="w-full border-4 border-dashed border-slate-600 hover:border-indigo-500 hover:bg-indigo-900/10 rounded-2xl p-16 text-center cursor-pointer transition-all">
              <input id="resume-input" type="file" accept=".pdf" className="hidden"
                onChange={handleFileChange} />
              {file ? (
                <><div className="text-6xl mb-4">📄</div><p className="text-green-400 font-bold text-2xl">{file.name}</p></>
              ) : (
                <><div className="text-6xl mb-4">📂</div><p className="text-slate-400 text-lg">Click to select resume PDF</p></>
              )}
            </div>
            <div className="flex gap-4 w-full mt-4">
               {isEditingResume && (
                  <button onClick={() => setIsEditingResume(false)} className="flex-1 py-4 bg-slate-800 hover:bg-slate-700 text-white font-bold rounded-xl transition-all">Cancel</button>
               )}
              <button onClick={handleUpload} disabled={!file || loading}
                className="flex-[2] py-4 bg-indigo-600 hover:bg-indigo-500 text-white text-lg font-black rounded-xl transition-all disabled:opacity-40 shadow-lg shadow-indigo-900/50">
                {loading ? 'Uploading...' : '⬆ Upload & Analyze'}
              </button>
            </div>
          </div>
      ) : (
         // Single view
         <div className="flex flex-col gap-6 items-center h-full max-w-4xl mx-auto w-full">
            
            {/* Agent Analysis */}
            <div className="w-full flex flex-col gap-6">
               
               {!review ? (
                  <div className="bg-slate-900 rounded-2xl border border-slate-700 p-12 text-center shadow-xl">
                     <div className="text-7xl mb-6">🤖</div>
                     <h3 className="text-3xl font-bold text-white mb-4">Resume Ready for Analysis</h3>
                     <p className="text-slate-400 mb-10 text-lg">Agent 3 will scan your resume against ATS algorithms and provide strict improvement suggestions.</p>
                     <button onClick={handleReview} disabled={loading}
                        className="w-full py-5 bg-gradient-to-r from-indigo-600 to-fuchsia-600 hover:from-indigo-500 hover:to-fuchsia-500 text-white text-xl font-black rounded-xl transition-all disabled:opacity-40 shadow-lg shadow-indigo-900/50">
                        {loading ? 'Analyzing with AI...' : '🔍 Start AI Review'}
                     </button>
                  </div>
               ) : (
                  <>
                     {/* ATS Score Box */}
                     <div className="bg-slate-900 rounded-2xl border border-slate-700 p-8 flex items-center gap-8 shadow-xl">
                        <div className="text-center shrink-0">
                           <div className={`text-6xl font-black ${atsColor}`}>{review.atsScore}</div>
                           <div className="text-slate-400 font-bold mt-2 uppercase tracking-wider text-sm">ATS Score</div>
                        </div>
                        <div className="flex-1">
                           <div className="w-full bg-slate-800 rounded-full h-4 mb-4 border border-slate-700">
                           <div className={`h-full rounded-full transition-all duration-1000 ${review.atsScore >= 80 ? 'bg-green-500' : review.atsScore >= 60 ? 'bg-yellow-500' : 'bg-red-500'} shadow-[0_0_15px_currentColor]`}
                              style={{ width: `${review.atsScore}%` }} />
                           </div>
                           <p className="text-slate-400 text-sm font-semibold mb-3">Missing Keywords Detected:</p>
                           <div className="flex flex-wrap gap-2">
                           {review.missingKeywords.map(k => (
                              <span key={k} className="text-sm bg-red-900/30 text-red-400 border border-red-800/50 px-3 py-1.5 rounded-lg font-bold shadow-sm">+{k}</span>
                           ))}
                           </div>
                        </div>
                     </div>

                     {/* Strengths & Suggestions side by side or stacked */}
                     <div className="flex flex-col gap-6">
                        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-6 shadow-xl">
                           <h3 className="text-base font-black text-green-400 uppercase tracking-widest mb-4 flex items-center gap-2">✅ Identified Strengths</h3>
                           <ul className="grid grid-cols-1 md:grid-cols-2 gap-3">
                           {review.strengths.map((s, i) => (
                              <li key={i} className="text-slate-200 text-sm flex items-start gap-3 bg-slate-800/50 p-4 rounded-xl border border-slate-700/50 shadow-sm font-medium">
                                 <span className="text-green-500 mt-0.5">●</span> <span>{s}</span>
                              </li>
                           ))}
                           </ul>
                        </div>
                        
                        <div className="bg-slate-900 rounded-2xl border border-slate-700 p-6 shadow-xl">
                           <h3 className="text-base font-black text-indigo-400 uppercase tracking-widest mb-6 flex items-center gap-2">💡 AI Suggestions</h3>
                           <div className="flex flex-col gap-5">
                           {suggestions.map(s => (
                              <div key={s.suggestionId} className={`rounded-xl border-2 p-5 ${SEV_COLOR[s.severity]} shadow-inner`}>
                                 <div className="flex items-center gap-3 mb-3">
                                    <span className={`text-[11px] font-black px-3 py-1 rounded uppercase tracking-wider ${SEV_BADGE[s.severity]} shadow-sm`}>{s.severity} PRIORITY</span>
                                    <span className="text-sm font-bold text-slate-300">{s.category}</span>
                                 </div>
                                 <p className="text-slate-100 text-base font-medium mb-5 leading-relaxed">{s.message}</p>
                                 {s.accepted === null ? (
                                    <div className="flex gap-3">
                                       <button onClick={() => setOptimizedResume(optimizedResume + '\n\n' + s.message)}
                                       className="flex-1 text-sm py-3 bg-green-600 hover:bg-green-500 text-white font-bold rounded-xl transition-all shadow-lg shadow-green-900/30">Add Suggestion</button>
                                    </div>
                                 ) : (
                                    <div className={`text-sm font-bold px-4 py-3 rounded-xl text-center shadow-inner ${s.accepted ? 'bg-green-900/30 text-green-400 border border-green-800/50' : 'bg-slate-800 text-slate-500 border border-slate-700'}`}>
                                       {s.accepted ? '✓ Fix Applied to Resume' : '✗ Suggestion Rejected'}
                                    </div>
                                 )}
                              </div>
                           ))}
                           </div>
                           <h3 className="text-base font-black text-indigo-400 uppercase tracking-widest mt-8 mb-4 flex items-center gap-2">📝 Manual Resume Editor (Raw Text)</h3>
                           <textarea
                               className="w-full h-64 bg-slate-800 text-slate-200 p-4 rounded-xl border border-slate-600 focus:outline-none focus:border-indigo-500 font-mono text-sm leading-relaxed"
                               value={optimizedResume}
                               onChange={(e) => setOptimizedResume(e.target.value)}
                               placeholder="Paste or edit your resume text here..."
                           />
                           <button onClick={() => {
                               toast.success("Manual text updated!");
                           }} disabled={loading}
                               className="mt-6 w-full py-4 bg-slate-700 hover:bg-slate-600 text-white font-black rounded-xl transition-all shadow-lg shadow-slate-900/50">
                               💾 Update Manual Text
                            </button>
                         </div>
                      </div>
                  </>
               )}
            </div>
         </div>
      )}
    </div>
  );
}
