
export async function sendChatMessage(message, signal) {
    const response = await fetch("/api/chat", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({ message }),
        signal,
    });

    if (!response.ok) {
        throw new Error(`Chat request failed: HTTP ${response.status}`);
    }

    const data = await response.json();
    return data.response;
}
