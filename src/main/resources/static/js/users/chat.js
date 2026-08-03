import { csrfHeaderName, csrfToken } from "../csrf.js";

const chatId = window.location.pathname.split('/').pop();

const form = document.getElementById('chat-form');
const messagesContainer = document.getElementById('chat-messages');
const input = document.getElementById('chat-input');
const sendBtn = document.getElementById('send-btn');

const CURRENT_USER_ID = Number(messagesContainer?.dataset.userId);

function isNearBottom() {
    if (!messagesContainer) {
        return true;
    }

    const distanceFromBottom =
        messagesContainer.scrollHeight -
        messagesContainer.scrollTop -
        messagesContainer.clientHeight;

    return distanceFromBottom < 120;
}

function scrollMessagesToBottom() {
    if (!messagesContainer) {
        return;
    }

    messagesContainer.scrollTop =
        messagesContainer.scrollHeight;
}

function removeEmptyMessage() {
    const emptyMessage =
        messagesContainer?.querySelector('.chat-empty');

    emptyMessage?.remove();
}

function formatTime(date) {
    const parsedDate = new Date(date);

    return parsedDate.getHours()
            .toString()
            .padStart(2, '0')
        + ':'
        + parsedDate.getMinutes()
            .toString()
            .padStart(2, '0');
}

function renderMessage(message) {
    const isOwn =
        Number(message.senderId) === CURRENT_USER_ID;

    const wrapper = document.createElement('div');
    wrapper.className =
        `message-row ${
            isOwn ? 'own-message' : 'other-message'
        }`;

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
    meta.textContent = formatTime(message.sentAt);

    bubble.appendChild(text);
    bubble.appendChild(meta);
    wrapper.appendChild(bubble);

    return wrapper;
}

function renderMessages(messages) {
    const shouldScroll = isNearBottom();

    messagesContainer.innerHTML = '';

    if (!messages || messages.length === 0) {
        const empty = document.createElement('div');
        empty.className = 'chat-empty';
        empty.textContent =
            'No messages yet. Start the conversation.';

        messagesContainer.appendChild(empty);
        return;
    }

    messages.forEach(message => {
        messagesContainer.appendChild(
            renderMessage(message)
        );
    });

    if (shouldScroll) {
        scrollMessagesToBottom();
    }
}

async function loadMessages() {
    const response = await fetch(
        `/api/chats/${chatId}/messages`
    );

    if (!response.ok) {
        return;
    }

    const messages = await response.json();
    renderMessages(messages);
}

async function sendMessage() {
    const content = input.value.trim();

    if (!content) {
        return;
    }

    sendBtn.disabled = true;

    try {
        const response = await fetch(
            `/api/chats/${chatId}/messages`,
            {
                method: 'POST',
                headers: {
                    'Content-Type': 'text/plain',
                    [csrfHeaderName]: csrfToken
                },
                body: content
            }
        );

        if (response.ok) {
            const message = await response.json();

            removeEmptyMessage();

            messagesContainer.appendChild(
                renderMessage(message)
            );

            scrollMessagesToBottom();

            input.value = '';
            input.focus();
        } else {
            alert('Could not send message.');
        }
    } catch (error) {
        console.error(error);
        alert('Network error.');
    } finally {
        sendBtn.disabled = false;
    }
}

form?.addEventListener('submit', async event => {
    event.preventDefault();
    await sendMessage();
});

window.addEventListener('load', async () => {
    await loadMessages();
    scrollMessagesToBottom();
});

setInterval(loadMessages, 3000);