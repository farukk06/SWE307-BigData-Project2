
import { useEffect, useRef, useState } from "react";
import { sendChatMessage } from "../services/chatApi";

export default function ChatPage() {
    const [messages, setMessages] = useState(() => {
  try {
    const savedMessages = localStorage.getItem("swe307-chat-messages");

    return savedMessages ? JSON.parse(savedMessages) : [];
  } catch {
    return [];
  }
});
    const [input, setInput] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const messagesEndRef = useRef(null);
    const requestControllerRef = useRef(null);

    useEffect(() => {
        messagesEndRef.current?.scrollIntoView({
            behavior: "smooth",
        });
    }, [messages, loading]);

    useEffect(() => {
        return () => {
            requestControllerRef.current?.abort();
        };
    }, []);


    useEffect(() => {
        try {
            localStorage.setItem(
                "swe307-chat-messages",
                JSON.stringify(messages)
            );
        } catch (error) {
            console.error("Chat history could not be saved:", error);
        }
    }, [messages]);

    async function handleSubmit(event) {
        event.preventDefault();

        const content = input.trim();

        if (!content || loading || content.length > 4000) return;

        setMessages((previous) => [
            ...previous,
            { role: "user", content },
        ]);

        setInput("");
        setError("");
        setLoading(true);

        const controller = new AbortController();
        requestControllerRef.current = controller;

        try {
            const answer = await sendChatMessage(content, controller.signal);

            if (!controller.signal.aborted) {
                setMessages((previous) => [
                    ...previous,
                    { role: "assistant", content: answer },
                ]);
            }
        } catch (err) {
            if (err.name !== "AbortError") {
                setError("Failed to get a response from Llama 3.2.");
            }
        } finally {
            if (!controller.signal.aborted) {
                setLoading(false);
            }
        }
    }

    return (
        <main className="page">
            <div className="page-header">
                <h1>Local AI Chat</h1>
                <p>Chat with Llama 3.2 running locally through Ollama.</p>
            </div>

            <section className="chat-container chat-page-layout">
                <div className="chat-header">
                    <div className="chat-model">
                        <span className="model-indicator" />
                        <div>
                            <strong>Llama 3.2</strong>
                            <small>Local model via Ollama</small>
                        </div>
                    </div>
                    <div className="chat-header-actions">
  <span className="local-badge">Local AI</span>

  <button
    type="button"
    className="clear-chat-button"
    onClick={() => {
      setMessages([]);
      setError("");
    }}
    disabled={loading || messages.length === 0}
  >
    Clear Chat
  </button>
</div>
                </div>

                <div className="chat-messages chat-messages-expanded">
                    {messages.length === 0 && (
                        <div className="chat-empty">
                            <h2>How can I help you?</h2>
                            <p>Ask a question to start a conversation.</p>
                        </div>
                    )}

                    {messages.map((message, index) => (
                        <div
                            key={index}
                            className={`chat-message ${message.role}`}
                        >
              <span className="message-author">
                {message.role === "user" ? "You" : "Llama 3.2"}
              </span>
                            <div className="message-bubble">
                                {message.content}
                            </div>
                        </div>
                    ))}

                    {loading && (
                        <div className="chat-message assistant">
                            <span className="message-author">Llama 3.2</span>
                            <div className="message-bubble typing">
                                Generating response...
                            </div>
                        </div>
                    )}

                    <div ref={messagesEndRef} />
                </div>

                <form className="chat-form" onSubmit={handleSubmit}>
                    {error && <p className="error-message">{error}</p>}

                    <div className="chat-input-row">
            <textarea
                value={input}
                onChange={(event) => setInput(event.target.value)}
                placeholder="Ask Llama 3.2 something..."
                rows={2}
                maxLength={4000}
                disabled={loading}
                onKeyDown={(event) => {
                    if (event.key === "Enter" && !event.shiftKey) {
                        event.preventDefault();
                        event.currentTarget.form?.requestSubmit();
                    }
                }}
            />

                        <button
                            className="send-button"
                            type="submit"
                            disabled={loading || !input.trim()}
                        >
                            {loading ? "Waiting..." : "Send"}
                        </button>
                    </div>
                </form>
            </section>
        </main>
    );
}
