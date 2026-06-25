"use client";

import { useState } from 'react';

interface Progress {
  completedLessons: number;
  score: number;
  progress: number;
  badge: string;
  currentTopic: string;
}

export default function Home() {
  const [topic, setTopic] = useState('AI basics');
  const [lesson, setLesson] = useState('');
  const [quiz, setQuiz] = useState('');
  const [question, setQuestion] = useState('');
  const [response, setResponse] = useState('');
  const [quizAnswer, setQuizAnswer] = useState('');
  const [quizFeedback, setQuizFeedback] = useState('');
  const [progress, setProgress] = useState<Progress | null>(null);
  const [loading, setLoading] = useState(false);

  async function fetchLesson() {
    setLoading(true);
    const res = await fetch(`/api/tutor/lesson?topic=${encodeURIComponent(topic)}`);
    const data = await res.json();
    setLesson(data.lesson);
    setLoading(false);
  }

  async function fetchQuiz() {
    setLoading(true);
    const res = await fetch('/api/tutor/quiz', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ topic }),
    });
    const data = await res.json();
    setQuiz(data.quizText);
    setLoading(false);
  }

  async function askTutor() {
    setLoading(true);
    const res = await fetch('/api/tutor/question', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ userId: 'student-1', question }),
    });
    const data = await res.json();
    setResponse(data.answer);
    setLoading(false);
  }

  async function loadProgress() {
    setLoading(true);
    const res = await fetch('/api/tutor/progress?userId=student-1');
    const data = await res.json();
    setProgress(data);
    setLoading(false);
  }

  async function submitQuizAnswer() {
    if (!quizAnswer.trim()) {
      setQuizFeedback('Please enter your answer.');
      return;
    }
    setLoading(true);
    setQuizFeedback('Submitting your answer...');
    // Simulate answer evaluation
    setTimeout(() => {
      setQuizFeedback('Great effort! Your answer has been recorded. Review the explanation and proceed to the next question.');
      setQuizAnswer('');
      setLoading(false);
    }, 1000);
  }

  return (
    <main style={{ padding: 24, fontFamily: 'system-ui, sans-serif' }}>
      <h1>AI Tutor</h1>
      <section style={{ marginBottom: 24 }}>
        <label>Topic:</label>
        <input value={topic} onChange={(e) => setTopic(e.target.value)} style={{ marginLeft: 8, width: '240px' }} />
        <button onClick={fetchLesson} style={{ marginLeft: 12 }}>Load Lesson</button>
        <button onClick={fetchQuiz} style={{ marginLeft: 12 }}>Generate Quiz</button>
      </section>
      <section style={{ marginBottom: 24 }}>
        <h2>Lesson</h2>
        <pre style={{ background: '#f4f4f4', padding: 16, minHeight: 120 }}>{lesson || 'No lesson loaded yet.'}</pre>
      </section>
      <section style={{ marginBottom: 24 }}>
        <h2>Quiz</h2>
        <pre style={{ background: '#f4f4f4', padding: 16, minHeight: 120 }}>{quiz || 'No quiz generated yet.'}</pre>
        {quiz && (
          <div>
            <textarea 
              value={quizAnswer} 
              onChange={(e) => setQuizAnswer(e.target.value)} 
              placeholder="Enter your answer here..."
              rows={4} 
              cols={70}
              style={{ marginTop: 12 }}
            />
            <div>
              <button onClick={submitQuizAnswer} style={{ marginTop: 12 }}>Submit Answer</button>
            </div>
            {quizFeedback && (
              <pre style={{ background: '#e8f5e9', padding: 12, marginTop: 12, color: '#2e7d32', borderRadius: 4 }}>
                {quizFeedback}
              </pre>
            )}
          </div>
        )}
      </section>
      <section style={{ marginBottom: 24 }}>
        <h2>Ask the Tutor</h2>
        <textarea value={question} onChange={(e) => setQuestion(e.target.value)} rows={4} cols={70} />
        <div>
          <button onClick={askTutor} style={{ marginTop: 12 }}>Ask</button>
        </div>
        <pre style={{ background: '#f4f4f4', padding: 16, minHeight: 120 }}>{response || 'Ask a question to the tutor.'}</pre>
      </section>
      <section style={{ marginBottom: 24 }}>
        <h2>Progress</h2>
        <button onClick={loadProgress}>Refresh Progress</button>
        {progress && (
          <div style={{ marginTop: 12, maxWidth: 560 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span>Topic</span>
              <strong>{progress.currentTopic}</strong>
            </div>
            <div style={{ marginTop: 8 }}>
              <div style={{ background: '#ddd', height: 16, width: '100%', borderRadius: 8 }}>
                <div style={{ background: '#4f46e5', width: `${progress.progress}%`, height: 16, borderRadius: 8 }} />
              </div>
              <div style={{ marginTop: 8 }}>{progress.progress}% complete</div>
            </div>
            <div style={{ marginTop: 12 }}>
              <div>Lessons completed: {progress.completedLessons}</div>
              <div>Score: {progress.score}</div>
              <div>Badge: {progress.badge}</div>
            </div>
          </div>
        )}
      </section>
      {loading && <div>Loading...</div>}
    </main>
  );
}
