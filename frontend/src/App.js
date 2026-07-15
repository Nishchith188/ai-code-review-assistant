import { useState } from "react";
import { reviewApi } from "./services/api";

const CSS = `
  * { box-sizing: border-box; margin: 0; padding: 0; }
  body { background: #0a0a0f; }
  .app {
    min-height: 100vh;
    background: #0a0a0f;
    color: #e4e4f0;
    font-family: 'Segoe UI', system-ui, sans-serif;
    padding: 40px 20px;
  }
  .container { max-width: 800px; margin: 0 auto; }
  .logo {
    font-size: 28px;
    font-weight: 800;
    margin-bottom: 8px;
  }
  .logo span { color: #7c7cff; }
  .subtitle { color: #8888a0; margin-bottom: 32px; font-size: 14px; }
  .input-row {
    display: flex;
    gap: 10px;
    margin-bottom: 24px;
  }
  input {
    flex: 1;
    background: #14141c;
    border: 1px solid #2a2a3a;
    border-radius: 8px;
    padding: 12px 14px;
    color: #e4e4f0;
    font-size: 14px;
  }
  input:focus { outline: none; border-color: #7c7cff; }
  button {
    background: #7c7cff;
    color: white;
    border: none;
    border-radius: 8px;
    padding: 12px 24px;
    font-weight: 600;
    cursor: pointer;
    font-size: 14px;
  }
  button:disabled { opacity: 0.5; cursor: not-allowed; }
  .card {
    background: #14141c;
    border: 1px solid #2a2a3a;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 20px;
  }
  .card-title {
    font-size: 12px;
    letter-spacing: 1px;
    text-transform: uppercase;
    color: #8888a0;
    margin-bottom: 12px;
    font-weight: 700;
  }
  .pr-title { font-size: 18px; font-weight: 700; margin-bottom: 4px; }
  .pr-meta { color: #8888a0; font-size: 13px; }
  .summary-text { line-height: 1.6; color: #c8c8d8; }
  .issue {
    display: flex;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid #1e1e2a;
  }
  .issue:last-child { border-bottom: none; }
  .issue-num {
    background: #7c7cff22;
    color: #7c7cff;
    width: 24px;
    height: 24px;
    border-radius: 6px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    font-weight: 700;
    flex-shrink: 0;
  }
  .issue-text { line-height: 1.5; color: #c8c8d8; font-size: 14px; }
  .error-box {
    background: #2a1418;
    border: 1px solid #4a2028;
    color: #ff8888;
    padding: 14px 18px;
    border-radius: 8px;
    margin-bottom: 20px;
    font-size: 14px;
  }
  .loader {
    text-align: center;
    color: #8888a0;
    padding: 40px 0;
  }
  .files-list { display: flex; flex-direction: column; gap: 8px; }
  .file-chip {
    display: flex;
    justify-content: space-between;
    background: #0e0e16;
    padding: 8px 12px;
    border-radius: 6px;
    font-size: 13px;
  }
  .file-name { color: #c8c8d8; font-family: monospace; }
  .file-stats { color: #666680; }
  .file-stats .add { color: #4ade80; }
  .file-stats .del { color: #f87171; }
`;

export default function App() {
  const [prUrl, setPrUrl] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [result, setResult] = useState(null);

  const handleAnalyze = async () => {
    if (!prUrl.trim()) return;
    setLoading(true);
    setError("");
    setResult(null);
    try {
      const data = await reviewApi.analyzePr(prUrl.trim());
      setResult(data);
    } catch (e) {
      setError(e.message || "Something went wrong");
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <style>{CSS}</style>
      <div className="app">
        <div className="container">
          <div className="logo">Code<span>Review</span>AI</div>
          <div className="subtitle">Paste a GitHub PR link to get an AI-powered review</div>

          <div className="input-row">
            <input
              placeholder="https://github.com/owner/repo/pull/123"
              value={prUrl}
              onChange={(e) => setPrUrl(e.target.value)}
              onKeyDown={(e) => e.key === "Enter" && handleAnalyze()}
            />
            <button onClick={handleAnalyze} disabled={loading}>
              {loading ? "Analyzing..." : "Analyze"}
            </button>
          </div>

          {error && <div className="error-box">⚠ {error}</div>}
          {loading && <div className="loader">Fetching diff and running AI analysis…</div>}

          {result && !loading && (
            <>
              <div className="card">
                <div className="pr-title">{result.prTitle}</div>
                <div className="pr-meta">{result.repo} · PR #{result.prNumber}</div>
              </div>

              <div className="card">
                <div className="card-title">Summary</div>
                <div className="summary-text">{result.summary}</div>
              </div>

              <div className="card">
                <div className="card-title">Files Changed</div>
                <div className="files-list">
                  {result.filesChanged?.map((f, i) => (
                    <div key={i} className="file-chip">
                      <span className="file-name">{f.fileName}</span>
                      <span className="file-stats">
                        <span className="add">+{f.additions}</span>{" "}
                        <span className="del">-{f.deletions}</span>
                      </span>
                    </div>
                  ))}
                </div>
              </div>

              <div className="card">
                <div className="card-title">AI-Flagged Issues</div>
                {result.issues?.map((issue, i) => (
                  <div key={i} className="issue">
                    <div className="issue-num">{i + 1}</div>
                    <div className="issue-text">{issue}</div>
                  </div>
                ))}
              </div>
            </>
          )}
        </div>
      </div>
    </>
  );
}