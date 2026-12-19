{{-- Reusable delete dialog (2.6). Any button with data-confirm-* attributes opens it. --}}
<dialog id="confirmDialog" class="dialog">
    <form method="POST" id="confirmForm" action="">
        @csrf
        @method('DELETE')
        <h2 id="confirmTitle" class="dialog-title">Delete?</h2>
        <p id="confirmMessage" class="dialog-message"></p>
        <div class="dialog-actions">
            <button type="button" class="btn btn-light" id="confirmCancel">Cancel</button>
            <button type="submit" class="btn btn-danger" id="confirmSubmit">Delete</button>
        </div>
    </form>
</dialog>
