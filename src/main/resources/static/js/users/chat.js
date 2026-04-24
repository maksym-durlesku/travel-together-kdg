import { csrfHeaderName, csrfToken } from "../csrf.js";

const chatId = window.location.pathname.split('/').pop();

const messagesContainer = document.getElementById('chat-messages');
const input = document.getElementById('chat-input');
const sendBtn = document.getElementById('send-btn');

const CURRENT_USER_ID = Number(messagesContainer.dataset.userId);

async function loadMessages() {
    const response = await fetch(`/api/chats/${chatId}/messages`);
    if (!response.ok) return;

    const messages = await response.json();

    messagesContainer.innerHTML = messages.map(m => `
        <div class="message-row ${m.senderId == CURRENT_USER_ID ? 'own-message' : 'other-message'}">
            <div class="message-bubble">
                <div class="message-text">${m.content}</div>
                <div class="message-meta">${formatTime(m.sentAt)}</div>
            </div>
        </div>
    `).join('');

    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

if (sendBtn) {
    sendBtn.addEventListener('click', async (e) => {
        e.preventDefault();

        const content = input.value.trim();
        if (!content) return;

        const response = await fetch(`/api/chats/${chatId}/messages`, {
            method: 'POST',
            headers: {
                'Content-Type': 'text/plain',
                [csrfHeaderName]: csrfToken
            },
            body: content
        });

        if (response.ok) {
            input.value = '';
            await loadMessages();
        }
    });
}

function formatTime(date) {
    const d = new Date(date);
    return d.getHours().toString().padStart(2, '0') + ':' +
        d.getMinutes().toString().padStart(2, '0');
}

loadMessages();
setInterval(loadMessages, 3000);