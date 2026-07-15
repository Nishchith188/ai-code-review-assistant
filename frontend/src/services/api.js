const BASE_URL = process.env.REACT_APP_API_URL || "http://localhost:8081/api";

export const reviewApi = {
  analyzePr: async (prUrl) => {
    const response = await fetch(`${BASE_URL}/review/analyze`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ prUrl }),
    });
    const data = await response.json();
    if (!response.ok) {
      throw new Error(data.error || "Failed to analyze PR");
    }
    return data;
  },
};