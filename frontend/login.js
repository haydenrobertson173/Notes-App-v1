
const createAcctBtn = document.getElementById("create-acct-btn");
const loginBtn      = document.getElementById("login-btn");


createAcctBtn.addEventListener("click", 
    // enter new user into backend db
    () => {
        const username = document.getElementById("username-input").value;
        const password = document.getElementById("password-input").value;

        createNewUser(username, password);
    }
);

loginBtn.addEventListener("click", 
    // send request to backend to validate user
    () => {
        const username = document.getElementById("username-input").value;
        const password = document.getElementById("password-input").value;
        
        authenticateUser(username, password);   
    }
);

async function authenticateUser(username, password) {
    const response = await 
    fetch("http://localhost:8000/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            username: username,
            password: password
        })
    });

    const data = await response.json();
    console.log(data.userId);

    loadNotes(data.userId, username);
}

async function createNewUser(username, password) {
    const response = await 
    fetch("http://localhost:8000/register", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            username: username,
            password: password
        })
    })

    const data = await response.json();
    console.log(data.userId);

    loadNotes(data.userId, username);
}

function loadNotes(userId, username) {
    if (userId > 0) {
        // if user id is valid, move to next page and save the user Id in localStorage
        window.location.href = "notes-display.html";
        localStorage.setItem("userId", userId);
        localStorage.setItem("username", username);
    } else {
        // else, throw alert
        alert("Login failed");
    }
}

// if returned userId is negative, then login failed
// else, load next page with userId

