const STAGES = [
  { id: 1, label: 'Syllabus Analysis', icon: '📚' },
  { id: 2, label: 'Project Building', icon: '🛠️' },
  { id: 3, label: 'Resume Prep', icon: '📄' },
  { id: 4, label: 'Live Interview', icon: '🎤' },
];

export default function Sidebar({ activeStep, onStepClick }) {
  return (
    <aside className="w-64 min-h-screen bg-slate-900 border-r border-slate-700 p-6 flex flex-col gap-2">
      <div className="mb-8">
        <h1 className="text-xl font-bold text-indigo-400">CareerBridge AI</h1>
        <p className="text-xs text-slate-400 mt-1">Your placement companion</p>
      </div>

      <nav className="flex flex-col gap-1">
        {STAGES.map((stage, index) => {
          const isCompleted = stage.id < activeStep;
          const isActive = stage.id === activeStep;
          return (
            <div key={stage.id} className="flex flex-col">
              <button
                onClick={() => onStepClick(stage.id)}
                className={`flex items-center gap-3 px-4 py-3 rounded-lg text-sm font-medium transition-all
                  ${isActive ? 'bg-indigo-600 text-white' : ''}
                  ${isCompleted ? 'text-green-400 hover:bg-slate-800' : ''}
                  ${!isActive && !isCompleted ? 'text-slate-400 hover:bg-slate-800' : ''}`}
              >
                <span className="text-lg">{stage.icon}</span>
                <span>{stage.label}</span>
                {isCompleted && <span className="ml-auto text-green-400">✓</span>}
              </button>
              {index < STAGES.length - 1 && (
                <div className={`ml-7 w-0.5 h-4 ${isCompleted ? 'bg-green-400' : 'bg-slate-700'}`} />
              )}
            </div>
          );
        })}
      </nav>
    </aside>
  );
}
