const saveNoteBtn = document.getElementById("save-note-btn");





saveNoteBtn.addEventListener("click", () => {
    // save note and return to notes display page
    // grab info from text boxes
    const title = document.getElementById("new-note-title-input").value;
    const body = document.getElementById("new-note-body-input").value; 
    const userId = localStorage.getItem("userId");
    // I then need to send that info to backend to insert into db
    saveNote(userId, title, body);

    window.location.href = "notes-display.html";
})

async function saveNote(userId, title, body) {
    const response = await fetch("http://localhost:8000/create", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({
            userId: userId,
            title: title,
            body: body
        })
    }
    )
}