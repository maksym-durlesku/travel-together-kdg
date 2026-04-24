import { csrfHeaderName, csrfToken } from "../csrf.js";

const form = document.querySelector('#chat-form');
const input = document.querySelector('#chat-input');
const messagesContainer = document.querySelector('#messages');
const groupId = form?.getAttribute('data-group-id');
const currentUserId = Number(messagesContainer?.getAttribute('data-current-user-id'));

function renderMessage(message) {
    const isOwn = message.senderId === currentUserId;

    const wrapper = document.createElement('div');
    wrapper.className = `message-row ${isOwn ? 'own-message' : 'other-message'}`;

    const bubble = document.createElement('div');
    bubble.className = 'message-bubble';

    if (!isOwn) {
        const sender = document.createElement('div');
        sender.className = 'message-sender';
        sender.textContent = message.senderName;
        bubble.appendChild(sender);
    }

    const text = document.createElement('div');
    text.className = 'message-text';
    text.textContent = message.content;

    const meta = document.createElement('div');
    meta.className = 'message-meta';

    const date = new Date(message.sentAt);
    meta.textContent = date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

    bubble.appendChild(text);
    bubble.appendChild(meta);
    wrapper.appendChild(bubble);

    return wrapper;
}

form?.addEventListener('submit', async (e) => {
    e.preventDefault();

    const content = input.value.trim();
    if (!content) return;

    const response = await fetch(`/api/travel-groups/${groupId}/messages`, {
        method: 'POST',
        headers: {
            'Content-Type': 'text/plain',
            [csrfHeaderName]: csrfToken
        },
        body: content
    });

    if (response.ok) {
        const message = await response.json();
        const messageElement = renderMessage(message);
        messagesContainer.appendChild(messageElement);
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
        input.value = "";
    }
});