// Reusable delete confirmation dialog (SRS 2.6).
// Any button with data-confirm-* attributes opens it:
//   data-confirm-action   the URL the DELETE request is sent to
//   data-confirm-title    the question, for example "Delete user?"
//   data-confirm-message  what will happen
//   data-confirm-label    the red button text ("Delete" or "Delete forever")
(function () {
    const dialog = document.getElementById('confirmDialog');
    if (!dialog) {
        return;
    }

    const form = document.getElementById('confirmForm');
    const title = document.getElementById('confirmTitle');
    const message = document.getElementById('confirmMessage');
    const submit = document.getElementById('confirmSubmit');

    document.addEventListener('click', function (event) {
        const trigger = event.target.closest('[data-confirm-action]');
        if (!trigger) {
            return;
        }
        form.action = trigger.dataset.confirmAction;
        title.textContent = trigger.dataset.confirmTitle || 'Delete?';
        message.textContent = trigger.dataset.confirmMessage || '';
        submit.textContent = trigger.dataset.confirmLabel || 'Delete';
        dialog.showModal();
    });

    // Cancel closes the dialog and changes nothing
    document.getElementById('confirmCancel').addEventListener('click', function () {
        dialog.close();
    });

    // Clicking the dark area outside the box also cancels
    dialog.addEventListener('click', function (event) {
        if (event.target === dialog) {
            dialog.close();
        }
    });
})();
