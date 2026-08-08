
const notesContainer = document.getElementById("notes-display-notes-cont");
const createNoteBtn = document.getElementById("create-note-btn");
const logoutBtn = document.getElementById("logout-btn");
const userGreetCont = document.getElementById("user-greeting-cont");
const editSaveBtn = document.getElementById("edit-save-note-btn");
const editNoteTitle = document.getElementById("edit-note-title-input");
const editNoteBody = document.getElementById("edit-note-body-input");
const editModal = document.getElementById("modal-overlay");
const editModalBackBtn = document.getElementById("edit-back-note-btn");

let notes = [];
let currentEditNoteId = null;

// request note data from Server.java
window.onload = function() {
    const greeting = document.createElement("h1");
    greeting.textContent = `Hello ${localStorage.getItem("username")}`;
    greeting.className = "font-mono font-2xl font-bold"
    userGreetCont.appendChild(greeting);
    loadNotes();
};

// create note page
createNoteBtn.addEventListener("click", () => {
    window.location.href = "create-note.html";
})

// logout and return to login screen
logoutBtn.addEventListener("click", () => {
    localStorage.removeItem("userId");
    localStorage.removeItem("username");
    window.location.href = "login.html";
})

editSaveBtn.addEventListener("click", () => {
    const updatedNote = {
        userId: localStorage.getItem("userId"),
        id: currentEditNoteId,
        title: editNoteTitle.value,
        body: editNoteBody.value
    };

    editSaveNote(updatedNote);
    editModal.classList.add("hidden");
})

editModalBackBtn.addEventListener("click", () => {
    editModal.classList.add("hidden");
})

// retrieve notes from db
async function loadNotes() {
    // retrieve userId from localStorage
    const userId = localStorage.getItem("userId");

    // request notes from backend with userId in request body
    const response = await fetch("http://localhost:8000/notes", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({userId})
    });
    notes = await response.json();
    console.log(notes);

    renderNotes(notes);
}

// render notes 
function renderNotes(notes) {
    notesContainer.innerHTML = "";
    if (notes.length === 0) {
        const message = document.createElement("h1");
        message.textContent = "add note to get started!";
        message.className = "font-mono text-center py-2";
        notesContainer.appendChild(message);
    } else {
        for (const note of notes) {
            const noteRow = document.createElement("div");
            noteRow.className = "bg-white p-4 rounded-lg shadow flex justify-between items-center m-2 font-mono";
            
            const titleHeader = document.createElement("h3");
            titleHeader.textContent = note.title;

            const buttonCont = document.createElement("div");
            buttonCont.className = "flex gap-2 mt-2";

            // edit = view
            const editBtn = document.createElement("button");
            editBtn.textContent = "View";
            editBtn.className = "bg-blue-500 hover:bg-blue-600 text-white px-3 py-1 rounded transition";
            editBtn.addEventListener("click", () => {
                currentEditNoteId = note.id;
                editNote(note.title, note.body);
            })

            const deleteBtn = document.createElement("button");
            deleteBtn.textContent = "Trash";
            deleteBtn.className = "bg-red-400 hover:bg-red-600 text-white px-3 py-1 rounded";
            deleteBtn.addEventListener("click", () => {
                deleteNote(note.id);
            });
            
            buttonCont.appendChild(editBtn);
            buttonCont.appendChild(deleteBtn);
            noteRow.appendChild(titleHeader);
            noteRow.appendChild(buttonCont);
            notesContainer.appendChild(noteRow);
        }
    }
}

// delete note from db
async function deleteNote(noteId) {
    await fetch("http://localhost:8000/notes", {
        method: "DELETE",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({noteId})
    });
    notes = notes.filter(note => note.id !== noteId);
    renderNotes(notes);
}

function editNote(title, body) {
    editNoteTitle.value = title;
    editNoteBody.value = body;

    editModal.classList.remove("hidden");
}

async function editSaveNote(updatedNote) {
    await fetch("http://localhost:8000/notes", {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(updatedNote)
    })
    renderNotes(notes);
}