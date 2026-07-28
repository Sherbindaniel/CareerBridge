import { useState } from 'react';
import { useStudent } from '../context/StudentContext';
import { startDiagnostic, submitDiagnostic, getRoadmap } from '../api';

// ─── Demo Data ────────────────────────────────────────────────────────────────
const DEMO_QUESTIONS = [
  { id: 1, type: 'Aptitude', question: 'A train travels 360 km in 4 hours. What is its speed in m/s?', options: ['25 m/s', '90 m/s', '100 m/s', '40 m/s'], answer: 0 },
  { id: 2, type: 'Aptitude', question: 'If 6 workers complete a job in 12 days, how many days will 9 workers take?', options: ['6 days', '8 days', '10 days', '18 days'], answer: 1 },
  { id: 3, type: 'Aptitude', question: 'What is 15% of 240?', options: ['30', '36', '40', '45'], answer: 1 },
  { id: 4, type: 'Aptitude', question: 'Find the odd one out: 2, 3, 5, 7, 9, 11', options: ['9', '7', '5', '11'], answer: 0 },
  { id: 5, type: 'Aptitude', question: 'A shopkeeper sells an item at 20% profit. If cost is ₹500, what is selling price?', options: ['₹550', '₹580', '₹600', '₹620'], answer: 2 },
  { id: 6, type: 'DSA', question: 'What is the time complexity of Binary Search?', options: ['O(n)', 'O(log n)', 'O(n²)', 'O(1)'], answer: 1 },
  { id: 7, type: 'DSA', question: 'Which data structure uses LIFO principle?', options: ['Queue', 'Stack', 'Linked List', 'Tree'], answer: 1 },
  { id: 8, type: 'DSA', question: 'What is the worst-case time complexity of QuickSort?', options: ['O(n log n)', 'O(n)', 'O(n²)', 'O(log n)'], answer: 2 },
  { id: 9, type: 'DSA', question: 'Which traversal visits root first in a Binary Tree?', options: ['Inorder', 'Postorder', 'Preorder', 'Level Order'], answer: 2 },
  { id: 10, type: 'Coding', question: 'What does this return: [1,2,3].map(x => x * 2)?', options: ['[1,2,3]', '[2,4,6]', '[3,6,9]', 'undefined'], answer: 1 },
];

const DEMO_ROADMAP = {
  targetType: 'Product-Based',
  score: 7,
  weakAreas: ['Time & Work', 'Tree Traversals'],
  weeks: [
    { week: 1, focus: 'Aptitude Foundations', topics: ['Time & Work', 'Speed & Distance', 'Percentages'], status: 'current' },
    { week: 2, focus: 'DSA Basics', topics: ['Arrays', 'Strings', 'Linked Lists'], status: 'upcoming' },
    { week: 3, focus: 'Trees & Graphs', topics: ['Binary Trees', 'BFS/DFS', 'Graph Traversal'], status: 'upcoming' },
    { week: 4, focus: 'Dynamic Programming', topics: ['Memoization', 'Tabulation', 'Classic DP Problems'], status: 'upcoming' },
    { week: 5, focus: 'Mock Tests & Review', topics: ['Full Mock Test', 'Weak Area Revision', 'Speed Practice'], status: 'upcoming' },
  ],
};

const STARTER_CODE = `// Problem: Two Sum
// Given an array of integers nums and an integer target,
// return indices of the two numbers that add up to target.

function twoSum(nums, target) {
  // Write your solution here
  
}

// Test cases
console.log(twoSum([2, 7, 11, 15], 9));  // Expected: [0, 1]
console.log(twoSum([3, 2, 4], 6));        // Expected: [1, 2]
`;

const TYPE_COLOR = { Aptitude: 'text-blue-400 bg-blue-400/10', DSA: 'text-purple-400 bg-purple-400/10', Coding: 'text-green-400 bg-green-400/10' };

// ─── Step 1: Target Selection ─────────────────────────────────────────────────
function TargetSelection({ onSelect }) {
  const [selected, setSelected] = useState(null);
  const targets = [
    { id: 'service', label: 'Service-Based', example: 'TCS, Infosys, Wipro', icon: '🏢', desc: 'Focus on Aptitude, Verbal, Logical Reasoning. Pattern-based questions with speed.', color: 'border-blue-600 bg-blue-900/20' },
    { id: 'product', label: 'Product-Based', example: 'Amazon, Google, Flipkart', icon: '🚀', desc: 'Focus on DSA, System Design, Coding. Deep problem-solving skills required.', color: 'border-purple-600 bg-purple-900/20' },
  ];

  return (
    <div className="flex flex-col gap-6 max-w-2xl">
      <div>
        <h3 className="text-xl font-bold text-white">What's your target company type?</h3>
        <p className="text-slate-400 text-sm mt-1">This helps us customize your diagnostic test and study roadmap.</p>
      </div>
      <div className="grid grid-cols-2 gap-4">
        {targets.map(t => (
          <button key={t.id} onClick={() => setSelected(t.id)}
            className={`rounded-2xl border-2 p-6 text-left transition-all
              ${selected === t.id ? t.color + ' scale-[1.02]' : 'border-slate-700 bg-slate-900 hover:border-slate-500'}`}>
            <div className="text-4xl mb-3">{t.icon}</div>
            <h4 className="text-white font-bold text-lg">{t.label}</h4>
            <p className="text-indigo-400 text-xs font-medium mb-2">{t.example}</p>
            <p className="text-slate-400 text-sm">{t.desc}</p>
          </button>
        ))}
      </div>
      <button onClick={() => selected && onSelect(selected)} disabled={!selected}
        className="py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-40">
        Start Diagnostic Test →
      </button>
    </div>
  );
}

// ─── Step 2: Diagnostic MCQ Test ─────────────────────────────────────────────
function DiagnosticTest({ targetType, onComplete }) {
  const [answers, setAnswers] = useState({});
  const [submitted, setSubmitted] = useState(false);
  const [score, setScore] = useState(0);

  const handleSelect = (qId, optIdx) => {
    if (!submitted) setAnswers(a => ({ ...a, [qId]: optIdx }));
  };

  const handleSubmit = () => {
    let correct = 0;
    DEMO_QUESTIONS.forEach(q => { if (answers[q.id] === q.answer) correct++; });
    setScore(correct);
    setSubmitted(true);
  };

  const answered = Object.keys(answers).length;

  return (
    <div className="flex flex-col gap-5 max-w-2xl">
      <div className="flex items-center justify-between">
        <div>
          <h3 className="text-xl font-bold text-white">Diagnostic Test</h3>
          <p className="text-slate-400 text-sm mt-0.5">10 mixed questions — Aptitude + DSA + Coding</p>
        </div>
        {!submitted && (
          <div className="text-right">
            <span className="text-indigo-400 font-bold text-lg">{answered}</span>
            <span className="text-slate-500 text-sm">/10 answered</span>
          </div>
        )}
        {submitted && (
          <div className="bg-slate-800 rounded-xl px-4 py-2 text-center">
            <div className={`text-2xl font-bold ${score >= 7 ? 'text-green-400' : score >= 5 ? 'text-yellow-400' : 'text-red-400'}`}>{score}/10</div>
            <div className="text-slate-400 text-xs">Score</div>
          </div>
        )}
      </div>

      {/* Progress bar */}
      {!submitted && (
        <div className="w-full bg-slate-800 rounded-full h-1.5">
          <div className="bg-indigo-500 h-1.5 rounded-full transition-all" style={{ width: `${answered * 10}%` }} />
        </div>
      )}

      <div className="flex flex-col gap-4">
        {DEMO_QUESTIONS.map((q, i) => {
          const userAns = answers[q.id];
          const isCorrect = userAns === q.answer;
          return (
            <div key={q.id} className={`bg-slate-900 rounded-2xl border p-5 transition-all
              ${submitted ? (isCorrect ? 'border-green-700' : userAns !== undefined ? 'border-red-700' : 'border-slate-700') : 'border-slate-700'}`}>
              <div className="flex items-center gap-2 mb-3">
                <span className="text-slate-500 text-sm font-medium">Q{i + 1}.</span>
                <span className={`text-xs font-semibold px-2 py-0.5 rounded-full ${TYPE_COLOR[q.type]}`}>{q.type}</span>
                {submitted && userAns !== undefined && (
                  <span className={`ml-auto text-sm ${isCorrect ? 'text-green-400' : 'text-red-400'}`}>
                    {isCorrect ? '✓ Correct' : '✗ Wrong'}
                  </span>
                )}
              </div>
              <p className="text-white text-sm font-medium mb-3">{q.question}</p>
              <div className="grid grid-cols-2 gap-2">
                {q.options.map((opt, idx) => {
                  let style = 'border-slate-700 text-slate-300 hover:border-indigo-500 hover:bg-indigo-900/20';
                  if (userAns === idx && !submitted) style = 'border-indigo-500 bg-indigo-900/30 text-white';
                  if (submitted) {
                    if (idx === q.answer) style = 'border-green-600 bg-green-900/30 text-green-300';
                    else if (userAns === idx) style = 'border-red-600 bg-red-900/30 text-red-300';
                    else style = 'border-slate-700 text-slate-500';
                  }
                  return (
                    <button key={idx} onClick={() => handleSelect(q.id, idx)}
                      className={`border rounded-xl px-3 py-2 text-sm text-left transition-all ${style}`}>
                      <span className="text-slate-500 mr-2">{String.fromCharCode(65 + idx)}.</span>{opt}
                    </button>
                  );
                })}
              </div>
            </div>
          );
        })}
      </div>

      {!submitted ? (
        <button onClick={handleSubmit} disabled={answered < 10}
          className="py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-all disabled:opacity-40">
          {answered < 10 ? `Answer all questions (${answered}/10)` : '📤 Submit Test'}
        </button>
      ) : (
        <button onClick={() => onComplete(score, targetType)}
          className="py-3 bg-green-600 hover:bg-green-700 text-white font-semibold rounded-xl transition-all">
          View My Roadmap & Practice →
        </button>
      )}
    </div>
  );
}

// ─── Step 3: Roadmap + Code Sandbox ──────────────────────────────────────────
function RoadmapAndSandbox({ score, targetType }) {
  const [code, setCode] = useState(STARTER_CODE);
  const [output, setOutput] = useState('');
  const [running, setRunning] = useState(false);

  const runCode = () => {
    setRunning(true);
    setOutput('');
    setTimeout(() => {
      try {
        const logs = [];
        const mockConsole = { log: (...args) => logs.push(args.map(String).join(' ')) };
        // Safe eval with mocked console
        const fn = new Function('console', code);
        fn(mockConsole);
        setOutput(logs.join('\n') || '// No output');
      } catch (e) {
        setOutput('Error: ' + e.message);
      }
      setRunning(false);
    }, 800);
  };

  const roadmap = { ...DEMO_ROADMAP, score, targetType };

  return (
    <div className="flex flex-col gap-6">
      {/* Score Banner */}
      <div className={`rounded-2xl border p-4 flex items-center gap-4
        ${score >= 7 ? 'border-green-700 bg-green-900/20' : score >= 5 ? 'border-yellow-700 bg-yellow-900/20' : 'border-red-700 bg-red-900/20'}`}>
        <div className={`text-4xl font-bold ${score >= 7 ? 'text-green-400' : score >= 5 ? 'text-yellow-400' : 'text-red-400'}`}>{score}/10</div>
        <div>
          <p className="text-white font-semibold">Diagnostic Complete — {targetType === 'product' ? 'Product-Based' : 'Service-Based'} Track</p>
          <p className="text-slate-400 text-sm">
            {score >= 7 ? 'Great foundation! Moving to advanced topics.' : score >= 5 ? 'Good start. Focusing on weak areas.' : 'Basics need work. Starting from fundamentals.'}
          </p>
          {roadmap.weakAreas.length > 0 && (
            <div className="flex gap-2 mt-1">
              <span className="text-xs text-slate-500">Weak areas:</span>
              {roadmap.weakAreas.map(w => <span key={w} className="text-xs text-red-400 bg-red-900/30 px-2 py-0.5 rounded-full">{w}</span>)}
            </div>
          )}
        </div>
      </div>

      <div className="grid grid-cols-2 gap-6">
        {/* Left — Roadmap Timeline */}
        <div className="flex flex-col gap-4">
          <h3 className="text-white font-bold">📅 Your Study Roadmap</h3>
          <div className="flex flex-col">
            {roadmap.weeks.map((week, i) => (
              <div key={week.week} className="flex gap-3">
                {/* Timeline line */}
                <div className="flex flex-col items-center">
                  <div className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold flex-shrink-0 border-2
                    ${week.status === 'current' ? 'bg-indigo-600 border-indigo-400 text-white' : 'bg-slate-800 border-slate-600 text-slate-400'}`}>
                    {week.status === 'current' ? '▶' : week.week}
                  </div>
                  {i < roadmap.weeks.length - 1 && <div className="w-0.5 flex-1 bg-slate-700 my-1 min-h-4" />}
                </div>
                {/* Content */}
                <div className={`flex-1 pb-5 ${i === roadmap.weeks.length - 1 ? '' : ''}`}>
                  <div className="flex items-center gap-2 mb-1">
                    <span className="text-white text-sm font-semibold">Week {week.week}: {week.focus}</span>
                    {week.status === 'current' && <span className="text-xs bg-indigo-600 text-white px-2 py-0.5 rounded-full">Current</span>}
                  </div>
                  <div className="flex flex-wrap gap-1">
                    {week.topics.map(t => (
                      <span key={t} className="text-xs text-slate-400 bg-slate-800 border border-slate-700 px-2 py-0.5 rounded-md">{t}</span>
                    ))}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Right — Code Sandbox */}
        <div className="flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <h3 className="text-white font-bold">💻 Code Sandbox</h3>
            <span className="text-xs text-slate-500 bg-slate-800 px-2 py-1 rounded-md">JavaScript</span>
          </div>

          {/* Problem Header */}
          <div className="bg-slate-900 rounded-xl border border-slate-700 p-3">
            <div className="flex items-center gap-2 mb-1">
              <span className="text-green-400 text-xs font-semibold bg-green-900/30 px-2 py-0.5 rounded-full">Easy</span>
              <span className="text-white text-sm font-medium">Two Sum</span>
            </div>
            <p className="text-slate-400 text-xs">Given an array of integers and a target, return indices of two numbers that add up to target.</p>
          </div>

          {/* Editor */}
          <div className="bg-slate-950 rounded-xl border border-slate-700 overflow-hidden flex flex-col">
            <div className="flex items-center gap-2 px-4 py-2 bg-slate-900 border-b border-slate-700">
              <div className="w-3 h-3 rounded-full bg-red-500" />
              <div className="w-3 h-3 rounded-full bg-yellow-500" />
              <div className="w-3 h-3 rounded-full bg-green-500" />
              <span className="text-slate-500 text-xs ml-2">solution.js</span>
            </div>
            <textarea
              value={code}
              onChange={e => setCode(e.target.value)}
              spellCheck={false}
              className="bg-slate-950 text-green-300 text-xs font-mono p-4 resize-none focus:outline-none h-52 leading-relaxed"
            />
          </div>

          {/* Run Button */}
          <button onClick={runCode} disabled={running}
            className="py-2.5 bg-green-700 hover:bg-green-600 text-white font-semibold rounded-xl transition-all text-sm disabled:opacity-50">
            {running ? '⏳ Running...' : '▶ Run Code'}
          </button>

          {/* Output */}
          <div className="bg-slate-950 rounded-xl border border-slate-700 p-3 min-h-16">
            <p className="text-xs text-slate-500 mb-1 font-semibold">OUTPUT</p>
            <pre className="text-green-400 text-xs font-mono whitespace-pre-wrap">
              {output || <span className="text-slate-600">// Click Run to see output</span>}
            </pre>
          </div>
        </div>
      </div>
    </div>
  );
}

// ─── Main Page ────────────────────────────────────────────────────────────────
export default function AptitudeCoachPage() {
  const { student } = useStudent();
  const [step, setStep] = useState(1); // 1 | 2 | 3
  const [targetType, setTargetType] = useState(null);
  const [testScore, setTestScore] = useState(null);

  const STEP_LABELS = ['Target Selection', 'Diagnostic Test', 'Roadmap & Practice'];

  return (
    <div className="flex flex-col gap-6 max-w-5xl">
      {/* Header */}
      <div>
        <h2 className="text-2xl font-bold text-white">Agent 7 — Aptitude & Coding Coach</h2>
        <p className="text-slate-400 mt-1">Diagnostic-first approach to build your personalized placement preparation plan.</p>
      </div>

      {/* Step Indicator */}
      <div className="flex items-center gap-2">
        {STEP_LABELS.map((label, i) => {
          const s = i + 1;
          const isActive = step === s;
          const isDone = step > s;
          return (
            <div key={s} className="flex items-center gap-2 flex-1">
              <div className={`flex items-center gap-2 px-3 py-2 rounded-xl text-sm transition-all
                ${isActive ? 'bg-indigo-600 text-white' : isDone ? 'bg-green-900/40 text-green-400' : 'bg-slate-800 text-slate-500'}`}>
                <span className={`w-5 h-5 rounded-full flex items-center justify-center text-xs font-bold flex-shrink-0
                  ${isActive ? 'bg-white text-indigo-600' : isDone ? 'bg-green-500 text-white' : 'bg-slate-700 text-slate-400'}`}>
                  {isDone ? '✓' : s}
                </span>
                <span className="hidden sm:block">{label}</span>
              </div>
              {i < STEP_LABELS.length - 1 && <div className={`h-0.5 flex-1 ${isDone ? 'bg-green-500' : 'bg-slate-700'}`} />}
            </div>
          );
        })}
      </div>

      {/* Step Content */}
      {step === 1 && (
        <TargetSelection onSelect={(type) => { setTargetType(type); setStep(2); }} />
      )}
      {step === 2 && (
        <DiagnosticTest targetType={targetType} onComplete={(score, type) => { setTestScore(score); setStep(3); }} />
      )}
      {step === 3 && (
        <RoadmapAndSandbox score={testScore} targetType={targetType} />
      )}
    </div>
  );
}
