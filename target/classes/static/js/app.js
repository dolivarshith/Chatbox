document.addEventListener('DOMContentLoaded', () => {
    const chatForm = document.getElementById('chat-form');
    const userInput = document.getElementById('user-input');
    const chatbox = document.getElementById('chatbox');
    const submitBtn = chatForm.querySelector('button');

    function addMessage(sender, text, isAi = false) {
        const msgDiv = document.createElement('div');
        msgDiv.className = `message ${isAi ? 'ai' : 'user'}`;
        
        const senderSpan = document.createElement('span');
        senderSpan.className = 'sender';
        senderSpan.textContent = sender + ':';
        
        const textSpan = document.createElement('span');
        textSpan.className = 'text';
        
        msgDiv.appendChild(senderSpan);
        msgDiv.appendChild(textSpan);
        chatbox.appendChild(msgDiv);
        
        if (isAi) {
            typeWriter(textSpan, text, 0);
        } else {
            textSpan.textContent = text;
            scrollToBottom();
        }
    }

    function typeWriter(element, text, index) {
        if (index < text.length) {
            element.textContent += text.charAt(index);
            scrollToBottom();
            let delay = Math.random() * 30 + 10; // Typing speed
            setTimeout(() => typeWriter(element, text, index + 1), delay);
        }
    }

    function scrollToBottom() {
        chatbox.scrollTop = chatbox.scrollHeight;
    }

    chatForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const message = userInput.value.trim();
        if (!message) return;

        addMessage('USER', message);
        userInput.value = '';
        
        userInput.disabled = true;
        submitBtn.disabled = true;

        try {
            const response = await fetch('/api/chat', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ message: message })
            });

            if (response.ok) {
                const data = await response.json();
                addMessage('NEO-7', data.response, true);
            } else {
                addMessage('SYSTEM', '>> ERROR: CONNECTION FAILED. SERVER OFFLINE.', true);
            }
        } catch (error) {
            console.error('Error fetching chat response:', error);
            addMessage('SYSTEM', '>> ERROR: NETWORK FAILURE. CHECK FLUX CAPACITORS.', true);
        } finally {
            userInput.disabled = false;
            submitBtn.disabled = false;
            userInput.focus();
        }
    });
});
