import { csrfHeaderName, csrfToken } from "../csrf.js";

const form = document.querySelector('#chat-form');
const input = document.querySelector('#chat-input');
const messagesContainer =
    document.querySelector('#messages');

const groupId =
    form?.getAttribute('data-group-id');

const currentUserId = Number(
    messagesContainer?.getAttribute(
        'data-current-user-id'
    )
);

function scrollMessagesToBottom() {
    if (!messagesContainer) {
        return;
    }

    messagesContainer.scrollTop =
        messagesContainer.scrollHeight;
}

function renderMessage(message) {
    const isOwn =
        message.senderId === currentUserId;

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

    const date = new Date(message.sentAt);

    meta.textContent = date.toLocaleTimeString([], {
        hour: '2-digit',
        minute: '2-digit'
    });

    bubble.appendChild(text);
    bubble.appendChild(meta);
    wrapper.appendChild(bubble);

    return wrapper;
}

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

async function loadMessages() {
    const response = await fetch(
        `/api/travel-groups/${groupId}/messages`
    );

    if (!response.ok) {
        return;
    }

    const messages = await response.json();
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

window.addEventListener('load', async () => {
    await loadMessages();
    scrollMessagesToBottom();
});

setInterval(loadMessages, 3000);

form?.addEventListener('submit', async event => {
    event.preventDefault();

    const content = input.value.trim();

    if (!content) {
        return;
    }

    const response = await fetch(
        `/api/travel-groups/${groupId}/messages`,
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
        input.value = '';
        input.focus();

        await loadMessages();
        scrollMessagesToBottom();
    } else {
        alert('Could not send message.');
    }
});