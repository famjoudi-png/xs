const LITELLM_BASE = 'http://localhost:4001/v1';

/**
 * Send a chat completion request to LiteLLM (OpenAI‑compatible) and return the response text.
 * No external API keys are required when LiteLLM is run locally against Ollama.
 *
 * @param {Array<Object>} messages - OpenAI‑style message array, e.g.
 *   [{role: 'system', content: '...'}, {role: 'user', content: '...'}]
 * @returns {Promise<string>} The content of the first choice message.
 */
async function generate(messages) {
  const response = await fetch(`${LITELLM_BASE}/chat/completions`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      model: 'qwen3-local',
      messages,
    }),
  });

  if (!response.ok) {
    const errText = await response.text();
    throw new Error(`LiteLLM error (${response.status}): ${errText}`);
  }

  const data = await response.json();
  // OpenAI‑compatible shape: data.choices[0].message.content
  if (data.choices && data.choices[0] && data.choices[0].message) {
    return data.choices[0].message.content;
  }

  // Fallback – return the whole JSON as string if shape is unexpected
  return JSON.stringify(data);
}

module.exports = { generate };