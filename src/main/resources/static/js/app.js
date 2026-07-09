// Global state
let currentUser = null;
let activeAtmSessionId = null;
let selectedAtmId = null;
let atmAtmCode = "";
let atmScreenState = "SELECT_MACHINE"; // SELECT_MACHINE, INSERT_CARD, TRANSACTION_MENU, SHOW_BALANCE, WITHDRAW_SUCCESS, LOCKED, ERROR

// DOM Load
document.addEventListener("DOMContentLoaded", () => {
    checkAuthStatus();
    loadAtmMachines();
});

// Alerts
function showAlert(message, type = "success") {
    const alertBox = document.getElementById("systemAlert");
    alertBox.className = `alert alert-${type}`;
    alertBox.innerHTML = `<span>${message}</span>`;
    alertBox.style.display = "block";
    
    // Auto hide after 5 seconds
    setTimeout(() => {
        alertBox.style.display = "none";
    }, 5000);
}

// Switch between Register and Login Tabs
function switchAuthTab(type) {
    const tabLogin = document.getElementById("tabLogin");
    const tabRegister = document.getElementById("tabRegister");
    const loginForm = document.getElementById("loginForm");
    const registerForm = document.getElementById("registerForm");

    if (type === 'login') {
        tabLogin.classList.add("active");
        tabRegister.classList.remove("active");
        loginForm.style.display = "block";
        registerForm.style.display = "none";
    } else {
        tabLogin.classList.remove("active");
        tabRegister.classList.add("active");
        loginForm.style.display = "none";
        registerForm.style.display = "block";
    }
}

// Switch between Transfer and Deposit/Withdraw
function switchServiceTab(type) {
    const tabTransfer = document.getElementById("tabTransfer");
    const tabDeposit = document.getElementById("tabDeposit");
    const serviceTransfer = document.getElementById("serviceTransfer");
    const serviceDeposit = document.getElementById("serviceDeposit");

    if (type === 'transfer') {
        tabTransfer.classList.add("active");
        tabDeposit.classList.remove("active");
        serviceTransfer.classList.add("active");
        serviceDeposit.classList.remove("active");
    } else {
        tabTransfer.classList.remove("active");
        tabDeposit.classList.add("active");
        serviceTransfer.classList.remove("active");
        serviceDeposit.classList.add("active");
    }
}

// Check Authentication Status
async function checkAuthStatus() {
    try {
        const response = await fetch("/api/auth/status");
        const status = await response.json();
        
        if (status.authenticated) {
            currentUser = status;
            document.getElementById("userDisplayName").innerText = `${status.firstName} ${status.lastName}`;
            document.getElementById("userDisplayRole").innerText = status.role;
            
            document.getElementById("authSection").style.display = "none";
            document.getElementById("dashboardSection").style.display = "grid";
            document.getElementById("headerNav").style.display = "flex";
            
            if (status.role === "ADMIN") {
                document.getElementById("customerTabs").style.display = "none";
                document.getElementById("adminPanel").style.display = "flex";
                // Hide customer panels
                document.querySelectorAll(".panel-content").forEach(el => el.style.display = "none");
                loadAdminPanel();
            } else {
                document.getElementById("customerTabs").style.display = "flex";
                document.getElementById("adminPanel").style.display = "none";
                switchCustomerTab('overview');
            }
            
            startNotificationPolling();
        } else {
            currentUser = null;
            document.getElementById("authSection").style.display = "flex";
            document.getElementById("dashboardSection").style.display = "none";
            document.getElementById("headerNav").style.display = "none";
            stopNotificationPolling();
        }
    } catch (e) {
        console.error("Auth status check failed", e);
    }
}

// Submit Sign In
async function submitLogin(e) {
    e.preventDefault();
    const email = document.getElementById("loginEmail").value;
    const password = document.getElementById("loginPassword").value;

    const formData = new URLSearchParams();
    formData.append("email", email);
    formData.append("password", password);

    try {
        const response = await fetch("/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData
        });

        if (response.ok) {
            showAlert("Logged in successfully!");
            checkAuthStatus();
        } else {
            const data = await response.json();
            showAlert(data.error || "Invalid credentials", "danger");
        }
    } catch (err) {
        showAlert("Connection error", "danger");
    }
}

// Submit Registration
async function submitRegister(e) {
    e.preventDefault();
    const firstName = document.getElementById("regFirstName").value;
    const lastName = document.getElementById("regLastName").value;
    const email = document.getElementById("regEmail").value;
    const password = document.getElementById("regPassword").value;

    try {
        const response = await fetch("/api/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ firstName, lastName, email, password })
        });

        const data = await response.json();
        if (response.ok) {
            showAlert("Registration successful! Please Sign In.");
            switchAuthTab('login');
            document.getElementById("loginEmail").value = email;
            document.getElementById("loginPassword").value = password;
        } else {
            showAlert(data.error || "Registration failed", "danger");
        }
    } catch (err) {
        showAlert("Connection error", "danger");
    }
}

// Logout
async function handleLogout() {
    try {
        const response = await fetch("/api/auth/logout", { method: "POST" });
        if (response.ok) {
            showAlert("Logged out successfully");
            checkAuthStatus();
        }
    } catch (e) {
        showAlert("Logout failed", "danger");
    }
}

// Load Dashboard Components
function loadDashboard() {
    loadAccounts();
    loadTransactions();
}

// Load Accounts List
async function loadAccounts() {
    try {
        const response = await fetch("/api/customer/accounts");
        if (!response.ok) return;
        const accounts = await response.json();
        
        const listDiv = document.getElementById("accountsList");
        const sourceSelect = document.getElementById("txSourceAcc");
        const dwSelect = document.getElementById("dwAccount");
        
        listDiv.innerHTML = "";
        sourceSelect.innerHTML = "";
        dwSelect.innerHTML = "";
        
        if (accounts.length === 0) {
            listDiv.innerHTML = "<p style='color: var(--text-secondary); text-align: center; width: 100%; padding: 1rem;'>No active accounts. Open a new current or savings account.</p>";
            return;
        }
        
        accounts.forEach(acc => {
            // Render Account Cards
            const card = document.createElement("div");
            card.className = "account-item";
            card.innerHTML = `
                <span class="account-type-badge">${acc.accountType}</span>
                <span class="account-num">${acc.accountNumber}</span>
                <span class="account-balance">₹${acc.balance.toFixed(2)}</span>
            `;
            listDiv.appendChild(card);
            
            // Populate select options
            const opt1 = document.createElement("option");
            opt1.value = acc.accountNumber;
            opt1.text = `${acc.accountType} (${acc.accountNumber}) - ₹${acc.balance.toFixed(2)}`;
            sourceSelect.add(opt1);
            
            const opt2 = document.createElement("option");
            opt2.value = acc.accountNumber;
            opt2.text = `${acc.accountType} (${acc.accountNumber}) - ₹${acc.balance.toFixed(2)}`;
            dwSelect.add(opt2);
        });
    } catch (e) {
        console.error("Failed to load accounts", e);
    }
}

// Load Recent Transactions
async function loadTransactions() {
    try {
        const response = await fetch("/api/customer/transactions/recent?limit=10");
        if (!response.ok) return;
        const txList = await response.json();
        
        const tbody = document.getElementById("transactionsList");
        tbody.innerHTML = "";
        
        if (txList.length === 0) {
            tbody.innerHTML = "<tr><td colspan='4' style='text-align: center; color: var(--text-muted);'>No transactions found.</td></tr>";
            return;
        }
        
        txList.forEach(tx => {
            const dateStr = new Date(tx.timestamp).toLocaleDateString();
            const badgeClass = `tx-badge tx-badge-${tx.transactionType.toLowerCase()}`;
            
            // Determine sign of transaction
            let isPositive = false;
            let targetAcc = tx.targetAccount ? tx.targetAccount.accountNumber : null;
            let sourceAcc = tx.sourceAccount ? tx.sourceAccount.accountNumber : null;
            
            if (tx.transactionType === "DEPOSIT") {
                isPositive = true;
            } else if (tx.transactionType === "TRANSFER") {
                // If the target belongs to the user, and source does not, it's incoming
                // For simplicity, let's look at target/source match
                // We'll show minus if source matches any of user accounts
                // Here we check if targetAccount belongs to user
                if (tx.targetAccount && tx.targetAccount.user && tx.targetAccount.user.id === currentUser.userId) {
                    // Check if source account is also owned by user
                    if (tx.sourceAccount && tx.sourceAccount.user && tx.sourceAccount.user.id === currentUser.userId) {
                        // Transfer between own accounts: Source is negative, target is positive
                        // Let's render as negative on main log, or simple neutral
                        isPositive = false;
                    } else {
                        isPositive = true;
                    }
                }
            }
            
            const amountPrefix = isPositive ? "+" : "-";
            const amountClass = isPositive ? "tx-amount tx-amount-positive" : "tx-amount tx-amount-negative";
            
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td><span class="${badgeClass}">${tx.transactionType}</span></td>
                <td><span class="${amountClass}">${amountPrefix}₹${tx.amount.toFixed(2)}</span></td>
                <td>${tx.description || "N/A"}</td>
                <td style="color: var(--text-muted); font-size: 0.8rem;">${dateStr}</td>
            `;
            tbody.appendChild(tr);
        });
        updateCashFlowAnalytics(txList);
    } catch (e) {
        console.error("Failed to load transactions", e);
    }
}

// Submit Transfer
async function submitTransfer(e) {
    e.preventDefault();
    const sourceAccountNumber = document.getElementById("txSourceAcc").value;
    const targetAccountNumber = document.getElementById("txTargetAccNum").value;
    const amount = document.getElementById("txTransferAmount").value;
    const description = document.getElementById("txTransferDesc").value;

    try {
        const response = await fetch("/api/customer/transactions/transfer", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ sourceAccountNumber, targetAccountNumber, amount, description })
        });
        
        const data = await response.json();
        if (response.ok) {
            showAlert("Transfer completed successfully!");
            document.getElementById("txTargetAccNum").value = "";
            document.getElementById("txTransferAmount").value = "";
            document.getElementById("txTransferDesc").value = "";
            loadDashboard();
        } else {
            showAlert(data.error || "Transfer failed", "danger");
        }
    } catch (err) {
        showAlert("Connection error", "danger");
    }
}

// Submit Deposit/Withdraw
async function submitDepositWithdraw(e) {
    e.preventDefault();
    const accountNumber = document.getElementById("dwAccount").value;
    const type = document.querySelector('input[name="dwType"]:checked').value;
    const amount = document.getElementById("dwAmount").value;
    const description = document.getElementById("dwDesc").value;
    
    const endpoint = `/api/customer/transactions/${type}`;

    try {
        const response = await fetch(endpoint, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ accountNumber, amount, description })
        });
        
        const data = await response.json();
        if (response.ok) {
            showAlert(`Cash ${type} completed successfully!`);
            document.getElementById("dwAmount").value = "";
            document.getElementById("dwDesc").value = "";
            loadDashboard();
        } else {
            showAlert(data.error || "Transaction failed", "danger");
        }
    } catch (err) {
        showAlert("Connection error", "danger");
    }
}

// Show/Hide Open Account Forms
function showOpenAccountModal() {
    document.getElementById("openAccountFormContainer").style.display = "block";
}
function hideOpenAccountModal() {
    document.getElementById("openAccountFormContainer").style.display = "none";
}

// Submit Open Account
async function submitOpenAccount() {
    const accountType = document.getElementById("newAccountType").value;
    
    try {
        const response = await fetch("/api/customer/accounts", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ accountType })
        });
        
        const data = await response.json();
        if (response.ok) {
            showAlert(`New ${accountType} account opened successfully!`);
            hideOpenAccountModal();
            loadDashboard();
        } else {
            showAlert(data.error || "Failed to open account", "danger");
        }
    } catch (err) {
        showAlert("Connection error", "danger");
    }
}

/* ========================================================================= */
/* ATM SIMULATOR FUNCTIONS                                                   */
/* ========================================================================= */

// Load ATM List from Backend
async function loadAtmMachines() {
    try {
        const response = await fetch("/api/atm/machines");
        if (!response.ok) return;
        const machines = await response.json();
        
        const select = document.getElementById("atmMachineSelect");
        // Clear previous options
        select.innerHTML = '<option value="">-- Choose ATM --</option>';
        
        machines.forEach(m => {
            const opt = document.createElement("option");
            opt.value = m.id;
            opt.text = `${m.atmCode} (${m.location})`;
            select.add(opt);
        });
    } catch (e) {
        console.error("ATM list fetch failed", e);
    }
}

// ATM Screen renderer helper
function updateAtmScreen(title, content, menuHtml = "") {
    const screen = document.getElementById("atmScreen");
    screen.innerHTML = `
        <div class="atm-screen-title">${title}</div>
        <div class="atm-screen-text" style="font-size:0.85rem;">${content}</div>
        ${menuHtml}
    `;
}

// Select ATM Machine
function initializeAtmTerminal() {
    const select = document.getElementById("atmMachineSelect");
    const id = select.value;
    const badge = document.querySelector(".atm-badge");
    const container = document.getElementById("atmLoginFormContainer");
    
    if (!id) {
        selectedAtmId = null;
        atmAtmCode = "";
        badge.innerText = "OFFLINE";
        badge.className = "atm-badge";
        container.style.display = "none";
        
        updateAtmScreen("WELCOME TO CORTEX BANK ATM", "PLEASE CHOOSE AN ATM MACHINE TO BEGIN", `
            <div class="form-group" style="max-width: 250px; margin: 1rem auto 0 auto; text-align: left;">
                <label style="color: #34d399;">Select Terminal</label>
                <select id="atmMachineSelect" class="form-control" style="background: #000; border-color: #10b981; color: #10b981;" onchange="initializeAtmTerminal()">
                    <option value="">-- Choose ATM --</option>
                </select>
            </div>
        `);
        loadAtmMachines(); // reload select values
        return;
    }

    selectedAtmId = id;
    const txt = select.options[select.selectedIndex].text;
    atmAtmCode = txt.split(" ")[0];

    badge.innerText = "ONLINE";
    badge.className = "atm-badge";
    badge.style.background = "#10b981";
    badge.style.color = "#000";
    
    // Switch state
    atmScreenState = "INSERT_CARD";
    container.style.display = "block";
    document.getElementById("atmPinInput").value = "";
    
    renderInsertCardScreen();
}

function renderInsertCardScreen() {
    updateAtmScreen(
        "CARD INSERTED",
        `TERMINAL: ${atmAtmCode}<br>CARD NUMBER: 1111222233334444<br><br>PLEASE INPUT YOUR 4-DIGIT PIN CODE ON KEYPAD AND PRESS ENTER.`
    );
}

// Handle Keypad Press
function pressAtmKey(key) {
    if (!selectedAtmId) return;

    const pinField = document.getElementById("atmPinInput");

    if (key === 'CANCEL') {
        // Reset/Cancel ATM session
        if (activeAtmSessionId) {
            handleAtmLogout();
        } else {
            initializeAtmTerminal();
        }
        return;
    }

    if (key === 'CLEAR') {
        pinField.value = "";
        return;
    }

    if (key === 'ENTER') {
        if (atmScreenState === "INSERT_CARD") {
            submitAtmLogin();
        }
        return;
    }

    // Append to PIN (max 4 digits)
    if (pinField.value.length < 4) {
        pinField.value += key;
    }
}

// Authenticate ATM Card
async function submitAtmLogin() {
    const cardNumber = document.getElementById("atmCardNumInput").value;
    const pin = document.getElementById("atmPinInput").value;

    if (pin.length !== 4) {
        updateAtmScreen("ERROR", "PIN MUST BE EXACTLY 4 DIGITS.<br>PRESS CLEAR AND RE-ENTER.");
        return;
    }

    updateAtmScreen("VALIDATING", "AUTHENTICATING CARD SECURITY CREDENTIALS...");

    try {
        const response = await fetch("/api/atm/auth", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ cardNumber, pin, atmId: selectedAtmId })
        });

        const data = await response.json();
        
        if (response.ok) {
            activeAtmSessionId = data.sessionId;
            atmScreenState = "TRANSACTION_MENU";
            document.getElementById("atmLoginFormContainer").style.display = "none";
            renderAtmMainMenu(data.accountOwner);
        } else {
            document.getElementById("atmPinInput").value = ""; // Clear pin
            atmScreenState = "ERROR";
            updateAtmScreen("ACCESS DENIED", `ERROR: ${data.error}<br><br>PRESS CANCEL TO RETRY.`);
        }
    } catch (e) {
        updateAtmScreen("CONNECTION FAIL", "DATABASE LINK OFFLINE.<br><br>PRESS CANCEL.");
    }
}

// Render ATM Options Menu
function renderAtmMainMenu(ownerName) {
    updateAtmScreen(
        "ATM TRANSACTION OPTIONS",
        `WELCOME: ${ownerName.toUpperCase()}<br>CHOOSE ACTIONS BELOW:`,
        `
        <div class="atm-menu-buttons">
            <button class="atm-btn" onclick="triggerAtmWithdrawal(20)">WITHDRAW ₹20</button>
            <button class="atm-btn" onclick="triggerAtmWithdrawal(100)">WITHDRAW ₹100</button>
            <button class="atm-btn" onclick="handleAtmCheckBalance()">CHECK BALANCE</button>
            <button class="atm-btn" onclick="triggerAtmCustomWithdrawal()">CUSTOM WITHDRAWAL</button>
            <button class="atm-btn" onclick="handleAtmLogout()" style="grid-column: span 2; border-color: var(--danger); color: var(--danger);">EXIT / TERMINATE</button>
        </div>
        `
    );
}

// Check Balance in ATM
async function handleAtmCheckBalance() {
    if (!activeAtmSessionId) return;
    
    updateAtmScreen("RETRIEVING", "COMMUNICATING WITH CORE LEDGER ACCOUNT...");
    
    try {
        const response = await fetch(`/api/atm/session/${activeAtmSessionId}`);
        const data = await response.json();
        
        if (response.ok) {
            atmScreenState = "SHOW_BALANCE";
            updateAtmScreen(
                "ACCOUNT BALANCE INQUIRY",
                `OWNER: ${data.accountOwner.toUpperCase()}<br>ACC NUM: ${data.accountNumber}<br>TYPE: ${data.accountType}<br><br>LEDGER BALANCE: ₹${data.balance.toFixed(2)}`,
                `<button class="btn btn-secondary" onclick="returnToMainMenu()" style="width: 100%; margin-top: 1rem; border-color: #10b981; color: #10b981; font-family: monospace;">MAIN MENU</button>`
            );
        } else {
            updateAtmScreen("SESSION ERROR", `${data.error}.<br><br>PRESS CANCEL.`);
        }
    } catch (e) {
        updateAtmScreen("ERROR", "DATABASE LINK FAILED.");
    }
}

// Trigger Fast ATM Withdrawal
async function triggerAtmWithdrawal(amount) {
    if (!activeAtmSessionId) return;

    updateAtmScreen("DISPENSING CASH", `PLEASE WAIT...<br>REQUESTED AMOUNT: ₹${amount.toFixed(2)}`);

    try {
        const response = await fetch("/api/atm/withdraw", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ sessionId: activeAtmSessionId, amount })
        });

        const data = await response.json();

        if (response.ok) {
            atmScreenState = "WITHDRAW_SUCCESS";
            updateAtmScreen(
                "TRANSACTION COMPLETE",
                `CASH DISPENSED: ₹${amount.toFixed(2)}<br>PLEASE TAKE YOUR BILLS.<br><br>TX ID: ${data.transactionId}`,
                `<button class="btn btn-secondary" onclick="returnToMainMenu()" style="width: 100%; margin-top: 1rem; border-color: #10b981; color: #10b981; font-family: monospace;">MAIN MENU</button>`
            );
            // Refresh online banking dashboard if logged in!
            if (currentUser) {
                loadDashboard();
            }
        } else {
            updateAtmScreen(
                "TRANSACTION REJECTED",
                `ERROR: ${data.error}<br><br>PRESS MAIN MENU TO RETRY.`,
                `<button class="btn btn-secondary" onclick="returnToMainMenu()" style="width: 100%; margin-top: 1rem; border-color: #10b981; color: #10b981; font-family: monospace;">MAIN MENU</button>`
            );
        }
    } catch (e) {
        updateAtmScreen("ERROR", "COMMUNICATION LINK TIMEOUT.");
    }
}

// Trigger Custom Withdrawal Screen
function triggerAtmCustomWithdrawal() {
    updateAtmScreen(
        "CUSTOM WITHDRAWAL",
        `ENTER AMOUNT MULTIPLE OF $10:`,
        `
        <div style="margin-top: 0.5rem; text-align: center;">
            <input type="number" id="atmCustomAmountVal" class="form-control" placeholder="Amount" step="10" min="10" style="background:#000; border-color:#10b981; color:#10b981; text-align:center; font-family:monospace; max-width:200px; margin: 0 auto 1rem auto;">
            <div style="display:flex; gap:0.5rem;">
                <button class="atm-btn" style="flex:1;" onclick="returnToMainMenu()">BACK</button>
                <button class="atm-btn" style="flex:1; background:rgba(16,185,129,0.1);" onclick="submitCustomAtmWithdrawal()">WITHDRAW</button>
            </div>
        </div>
        `
    );
}

function submitCustomAtmWithdrawal() {
    const val = parseInt(document.getElementById("atmCustomAmountVal").value);
    if (!val || val <= 0 || val % 10 !== 0) {
        alert("Amount must be a positive multiple of ₹10.");
        return;
    }
    triggerAtmWithdrawal(val);
}

// Return to Main Menu from nested screens
async function returnToMainMenu() {
    if (!activeAtmSessionId) return;

    try {
        const response = await fetch(`/api/atm/session/${activeAtmSessionId}`);
        const data = await response.json();
        
        if (response.ok) {
            atmScreenState = "TRANSACTION_MENU";
            renderAtmMainMenu(data.accountOwner);
        } else {
            handleAtmLogout();
        }
    } catch (e) {
        handleAtmLogout();
    }
}

// End ATM Session
async function handleAtmLogout() {
    if (activeAtmSessionId) {
        try {
            await fetch("/api/atm/logout", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ sessionId: activeAtmSessionId })
            });
        } catch (e) {
            console.error("ATM logout post failed", e);
        }
    }
    
    activeAtmSessionId = null;
    initializeAtmTerminal();
}

// Toggle password text visibility helper
function togglePasswordVisibility(fieldId, checkbox) {
    const field = document.getElementById(fieldId);
    if (field) {
        field.type = checkbox.checked ? "text" : "password";
    }
}

/* ==========================================
   NEW FRONTEND METHODS (PHASE 2)
   ========================================== */

let notifPollInterval = null;

// Tab Routing for Customer Dashboard Panels
function switchCustomerTab(tabName) {
    // Hide all panel content divs
    document.querySelectorAll(".panel-content").forEach(p => p.style.display = "none");
    // Remove active class from all tabs
    document.querySelectorAll(".d-tab").forEach(t => t.classList.remove("active"));

    // Activate selected panel and tab
    if (tabName === 'overview') {
        document.getElementById("panelOverview").style.display = "flex";
        document.getElementById("tabCustomerOverview").classList.add("active");
        loadDashboard();
    } else if (tabName === 'cards') {
        document.getElementById("panelCards").style.display = "flex";
        document.getElementById("tabCustomerCards").classList.add("active");
        loadCards();
    } else if (tabName === 'payees') {
        document.getElementById("panelPayees").style.display = "flex";
        document.getElementById("tabCustomerPayees").classList.add("active");
        loadPayees();
    } else if (tabName === 'fd') {
        document.getElementById("panelFD").style.display = "flex";
        document.getElementById("tabCustomerFD").classList.add("active");
        loadFDs();
    } else if (tabName === 'loans') {
        document.getElementById("panelLoans").style.display = "flex";
        document.getElementById("tabCustomerLoans").classList.add("active");
        loadLoans();
    } else if (tabName === 'statements') {
        document.getElementById("panelStatements").style.display = "flex";
        document.getElementById("tabCustomerStatements").classList.add("active");
        populateStatementAccounts();
    } else if (tabName === 'settings') {
        document.getElementById("panelSettings").style.display = "flex";
        document.getElementById("tabCustomerSettings").classList.add("active");
    }
}

/* --- Notifications Engine --- */
function startNotificationPolling() {
    fetchNotifications(); // Initial load
    if (!notifPollInterval) {
        notifPollInterval = setInterval(fetchNotifications, 10000); // Poll every 10s
    }
}

function stopNotificationPolling() {
    if (notifPollInterval) {
        clearInterval(notifPollInterval);
        notifPollInterval = null;
    }
}

function toggleNotifDropdown() {
    const drop = document.getElementById("notifDropdown");
    drop.classList.toggle("active");
}

// Close dropdown if clicking outside
window.addEventListener("click", (e) => {
    if (!e.target.closest(".notif-dropdown-wrapper")) {
        const drop = document.getElementById("notifDropdown");
        if (drop) drop.classList.remove("active");
    }
});

async function fetchNotifications() {
    if (!currentUser) return;
    try {
        const response = await fetch("/api/customer/notifications");
        if (!response.ok) return;
        const list = await response.json();
        
        const listDiv = document.getElementById("notifList");
        const badge = document.getElementById("notifBadge");
        
        // Count unread
        const unreadCount = list.filter(n => !n.isRead).length;
        if (unreadCount > 0) {
            badge.innerText = unreadCount;
            badge.style.display = "flex";
        } else {
            badge.style.display = "none";
        }
        
        listDiv.innerHTML = "";
        if (list.length === 0) {
            listDiv.innerHTML = "<div class='notif-empty'>No alerts found</div>";
            return;
        }
        
        list.forEach(notif => {
            const item = document.createElement("div");
            item.className = `notif-item ${notif.isRead ? '' : 'unread'}`;
            
            // Format time
            const d = new Date(notif.createdAt);
            const timeStr = d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
            
            item.innerHTML = `
                <div style="font-weight: 500;">${notif.message}</div>
                <div style="font-size: 0.7rem; color: var(--text-muted); margin-top: 0.2rem;">${timeStr}</div>
            `;
            listDiv.appendChild(item);
        });
    } catch (e) {
        console.error("Notifications poll error", e);
    }
}

async function markNotificationsAsRead() {
    try {
        const response = await fetch("/api/customer/notifications/read", { method: "POST" });
        if (response.ok) {
            fetchNotifications();
        }
    } catch (e) {
        console.error("Failed to mark notifications read", e);
    }
}

/* --- Card Management --- */
async function loadCards() {
    try {
        const response = await fetch("/api/customer/cards");
        if (!response.ok) return;
        const cards = await response.json();
        
        const container = document.getElementById("cardsContainer");
        container.innerHTML = "";
        
        if (cards.length === 0) {
            container.innerHTML = "<div style='color: var(--text-secondary); grid-column: span 3; text-align: center; padding: 2rem;'>No linked cards found. Request a new card to start using ATM terminal.</div>";
            return;
        }
        
        cards.forEach(card => {
            const cardEl = document.createElement("div");
            cardEl.className = `card-glass-bank ${card.isBlocked ? 'frozen' : ''}`;
            
            // Format 16-digit card number in groups of 4
            const numStr = card.cardNumber.replace(/(.{4})/g, '$1 ').trim();
            
            // Format expiration date (yyyy-MM-dd to MM/YY)
            const parts = card.expiryDate.split("-");
            const expStr = parts.length >= 2 ? `${parts[1]}/${parts[0].substring(2)}` : "12/30";

            cardEl.innerHTML = `
                ${card.isBlocked ? `<span class="freeze-tag" title="${card.freezeComments || 'No reason specified'}">FROZEN</span>` : ''}
                <div style="display:flex; justify-content:space-between; align-items:center;">
                    <div class="card-chip"></div>
                    <div class="card-bank-name">Cortex Platinum</div>
                </div>
                <div class="card-number">${numStr}</div>
                <div class="card-footer">
                    <div>
                        <div class="card-label">Card Holder</div>
                        <div class="card-val">${card.account.accountHolderName}</div>
                    </div>
                    <div>
                        <div class="card-label">Expires</div>
                        <div class="card-val">${expStr}</div>
                    </div>
                    <div>
                        <div class="card-label">CVV</div>
                        <div class="card-val">${card.cvv}</div>
                    </div>
                </div>
                <div style="display:flex; gap:0.5rem; margin-top: 1rem; border-top: 1px solid rgba(255,255,255,0.05); padding-top: 0.8rem;">
                    <button class="btn btn-secondary" style="flex:1; padding:0.3rem; font-size:0.75rem;" onclick="toggleCardFreeze(${card.id}, ${card.isBlocked})">
                        ${card.isBlocked ? 'Unfreeze' : 'Freeze Card'}
                    </button>
                    <button class="btn btn-secondary" style="flex:1; padding:0.3rem; font-size:0.75rem;" onclick="showResetPin(${card.id})">
                        Reset PIN
                    </button>
                </div>
            `;
            container.appendChild(cardEl);
        });
        loadCardRequests();
    } catch (e) {
        console.error("Cards load failed", e);
    }
}

async function toggleCardFreeze(cardId, isBlocked) {
    if (isBlocked) {
        try {
            const response = await fetch("/api/customer/cards/toggle-freeze", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ cardId, reason: "" })
            });
            if (response.ok) {
                showAlert("Card unblocked successfully!");
                loadCards();
            }
        } catch (e) {
            showAlert("Failed to toggle card status", "danger");
        }
    } else {
        document.getElementById("freezeCardId").value = cardId;
        document.getElementById("freezeCardReason").value = "";
        document.getElementById("freezeCardContainer").style.display = "block";
    }
}

function hideFreezeCardModal() {
    document.getElementById("freezeCardContainer").style.display = "none";
}

async function submitToggleFreeze() {
    const cardId = document.getElementById("freezeCardId").value;
    const reason = document.getElementById("freezeCardReason").value;
    if (!reason) {
        showAlert("Please enter a reason for freezing this card.", "danger");
        return;
    }

    try {
        const response = await fetch("/api/customer/cards/toggle-freeze", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ cardId, reason })
        });
        
        if (response.ok) {
            showAlert("Card frozen successfully!");
            hideFreezeCardModal();
            loadCards();
        } else {
            const data = await response.json();
            showAlert(data.error || "Failed to freeze card", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

function showResetPin(cardId) {
    document.getElementById("resetCardId").value = cardId;
    document.getElementById("resetCardPinVal").value = "";
    document.getElementById("resetPinContainer").style.display = "block";
}

function hideResetPinModal() {
    document.getElementById("resetPinContainer").style.display = "none";
}

async function submitResetPin() {
    const cardId = document.getElementById("resetCardId").value;
    const newPin = document.getElementById("resetCardPinVal").value;
    
    if (!newPin || newPin.length !== 4 || isNaN(newPin)) {
        showAlert("PIN must be 4 numeric digits.", "danger");
        return;
    }

    try {
        const response = await fetch("/api/customer/cards/change-pin", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ cardId, newPin })
        });
        
        if (response.ok) {
            showAlert("Card PIN updated successfully!");
            hideResetPinModal();
        } else {
            const data = await response.json();
            showAlert(data.error || "Failed to update PIN", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

async function showRequestCardModal() {
    try {
        const response = await fetch("/api/customer/accounts");
        if (!response.ok) return;
        const accounts = await response.json();
        
        const select = document.getElementById("requestCardAccount");
        select.innerHTML = "";
        accounts.forEach(a => {
            select.innerHTML += `<option value="${a.id}">${a.accountNumber} (${a.accountType})</option>`;
        });
        
        document.getElementById("requestCardContainer").style.display = "block";
    } catch (e) {
        console.error("Accounts load error", e);
    }
}

function hideRequestCardModal() {
    document.getElementById("requestCardContainer").style.display = "none";
}

async function submitRequestCard() {
    const accountId = document.getElementById("requestCardAccount").value;
    const comments = document.getElementById("requestCardComments").value;
    if (!accountId) return;

    try {
        const response = await fetch("/api/customer/cards/request", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ accountId, comments })
        });
        
        if (response.ok) {
            showAlert("Debit card application submitted successfully to administration!");
            document.getElementById("requestCardComments").value = "";
            hideRequestCardModal();
            loadCards();
        } else {
            const data = await response.json();
            showAlert(data.error || "Failed to request card", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

/* --- Payee Registry --- */
async function loadPayees() {
    try {
        const response = await fetch("/api/customer/payees");
        if (!response.ok) return;
        const payees = await response.json();
        
        const tableBody = document.getElementById("payeeRegistryList");
        tableBody.innerHTML = "";
        
        if (payees.length === 0) {
            tableBody.innerHTML = "<tr><td colspan='3' style='text-align:center; color:var(--text-muted);'>No saved payees found.</td></tr>";
            return;
        }

        payees.forEach(p => {
            const row = document.createElement("tr");
            row.innerHTML = `
                <td style="font-weight: 500;">${p.payeeName}</td>
                <td>${p.payeeAccountNumber}</td>
                <td>
                    <button class="btn btn-danger" style="padding:0.2rem 0.5rem; font-size:0.75rem;" onclick="deletePayee(${p.id})">Delete</button>
                </td>
            `;
            tableBody.appendChild(row);
        });
    } catch (e) {
        console.error("Payees load error", e);
    }
}

async function submitAddPayee(e) {
    e.preventDefault();
    const payeeName = document.getElementById("payeeNameInput").value;
    const payeeAccountNumber = document.getElementById("payeeAccInput").value;

    try {
        const response = await fetch("/api/customer/payees", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ payeeName, payeeAccountNumber })
        });

        const data = await response.json();
        if (response.ok) {
            showAlert("Payee added successfully!");
            document.getElementById("payeeNameInput").value = "";
            document.getElementById("payeeAccInput").value = "";
            loadPayees();
        } else {
            showAlert(data.error || "Failed to add payee", "danger");
        }
    } catch (err) {
        showAlert("Connection error", "danger");
    }
}

async function deletePayee(id) {
    if (!confirm("Are you sure you want to delete this payee?")) return;
    try {
        const response = await fetch(`/api/customer/payees/${id}`, { method: "DELETE" });
        if (response.ok) {
            showAlert("Payee deleted.");
            loadPayees();
        } else {
            const data = await response.json();
            showAlert(data.error || "Delete failed", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

async function updatePayeeSelectorOptions() {
    try {
        const response = await fetch("/api/customer/payees");
        if (!response.ok) return;
        const payees = await response.json();
        
        const select = document.getElementById("quickPayeeSelect");
        select.innerHTML = "<option value=''>-- Saved Payees --</option>";
        payees.forEach(p => {
            select.innerHTML += `<option value="${p.payeeAccountNumber}">${p.payeeName} (${p.payeeAccountNumber})</option>`;
        });
    } catch (e) {
        console.error("Load payees select error", e);
    }
}

function fillPayeeAccount(selectEl) {
    const val = selectEl.value;
    if (val) {
        document.getElementById("txTargetAccNum").value = val;
    }
}

/* --- Fixed Deposits --- */
async function loadFDs() {
    try {
        const response = await fetch("/api/customer/accounts");
        if (!response.ok) return;
        const accounts = await response.json();
        
        const sourceSelect = document.getElementById("fdSourceAcc");
        sourceSelect.innerHTML = "";
        accounts.forEach(a => {
            sourceSelect.innerHTML += `<option value="${a.accountNumber}">${a.accountNumber} (Bal: ₹${a.balance.toFixed(2)})</option>`;
        });

        updateFdSimulation();

        // Load investments
        const fdResponse = await fetch("/api/customer/fd");
        if (!fdResponse.ok) return;
        const fds = await fdResponse.json();
        
        const tableBody = document.getElementById("fdInvestmentsList");
        tableBody.innerHTML = "";
        
        if (fds.length === 0) {
            tableBody.innerHTML = "<tr><td colspan='7' style='text-align:center; color:var(--text-muted);'>No active Fixed Deposits.</td></tr>";
            return;
        }

        fds.forEach(fd => {
            let actionBtn = "";
            if (fd.status === "ACTIVE") {
                actionBtn = `<button class="btn btn-primary" style="padding:0.25rem 0.5rem; font-size:0.75rem;" onclick="claimFD(${fd.id})">Claim FD</button>`;
            } else {
                actionBtn = `<span style="color:var(--text-muted); font-size:0.75rem;">None</span>`;
            }

            const row = document.createElement("tr");
            row.innerHTML = `
                <td>FD-${fd.id}</td>
                <td>₹${fd.depositAmount.toFixed(2)}</td>
                <td style="color:var(--primary); font-weight:600;">${fd.interestRate.toFixed(2)}%</td>
                <td style="color:var(--success); font-weight:600;">₹${fd.maturityAmount.toFixed(2)}</td>
                <td>${fd.maturityDate}</td>
                <td><span class="badge-status badge-approved">${fd.status}</span></td>
                <td>${actionBtn}</td>
            `;
            tableBody.appendChild(row);
        });
    } catch (e) {
        console.error("FD load failed", e);
    }
}

function updateFdSimulation() {
    const amtInput = document.getElementById("fdAmountVal");
    const tenureSelect = document.getElementById("fdTenureVal");
    const resultDiv = document.getElementById("fdSimulationResult");
    
    const p = parseFloat(amtInput.value) || 1000.0;
    const n = parseInt(tenureSelect.value);
    
    let rate = 5.50;
    if (n <= 6) rate = 5.50;
    else if (n <= 12) rate = 6.50;
    else if (n <= 24) rate = 7.10;
    else rate = 7.50;

    const maturity = p * Math.pow(1 + (rate / 1200.0), n);
    const yieldAmt = maturity - p;

    resultDiv.innerHTML = `
        <div style="font-weight:700; color:var(--success); margin-bottom: 0.2rem;">Yield Projection:</div>
        <div>Maturity Yield: <b>₹${maturity.toFixed(2)}</b></div>
        <div>Interest Gained: <b>+₹${yieldAmt.toFixed(2)}</b></div>
        <div style="font-size:0.75rem; color:var(--text-muted); margin-top:0.3rem;">Compounded Monthly at ${rate}% Annual Rate.</div>
    `;
}

// Bind input changes to real-time simulator
document.getElementById("fdAmountVal").addEventListener("input", updateFdSimulation);

async function submitCreateFD(e) {
    e.preventDefault();
    const accountNumber = document.getElementById("fdSourceAcc").value;
    const depositAmount = document.getElementById("fdAmountVal").value;
    const tenureMonths = document.getElementById("fdTenureVal").value;

    try {
        const response = await fetch("/api/customer/fd/create", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ accountNumber, depositAmount, tenureMonths })
        });
        
        const data = await response.json();
        if (response.ok) {
            showAlert("Fixed Deposit created successfully!");
            document.getElementById("fdAmountVal").value = "";
            loadFDs();
        } else {
            showAlert(data.error || "Failed to create FD", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

/* --- Loans System --- */
function calculateEMI() {
    const pVal = parseFloat(document.getElementById("loanAmountSlider").value);
    const nVal = parseInt(document.getElementById("loanTenureSlider").value);
    
    document.getElementById("loanAmountText").innerText = `₹${pVal.toLocaleString('en-IN')}`;
    document.getElementById("loanTenureText").innerText = `${nVal} Months`;
    
    const r = 0.01; // 1% monthly rate
    const emi = (pVal * r * Math.pow(1 + r, nVal)) / (Math.pow(1 + r, nVal) - 1);
    const totalRepay = emi * nVal;

    document.getElementById("emiValDisplay").innerText = `₹${emi.toFixed(2)}`;
    document.getElementById("loanRepayDisplay").innerText = `₹${totalRepay.toFixed(2)}`;
}

async function loadLoans() {
    try {
        const response = await fetch("/api/customer/accounts");
        if (!response.ok) return;
        const accounts = await response.json();
        
        const select = document.getElementById("loanCreditAcc");
        select.innerHTML = "";
        accounts.forEach(a => {
            select.innerHTML += `<option value="${a.accountNumber}">${a.accountNumber} (${a.accountType})</option>`;
        });

        calculateEMI();

        // Load applications history
        const loanResponse = await fetch("/api/customer/loans");
        if (!loanResponse.ok) return;
        const loans = await response.json(); // wait, loans history
        const loansData = await loanResponse.json();
        
        const tableBody = document.getElementById("loansHistoryList");
        tableBody.innerHTML = "";
        
        if (loansData.length === 0) {
            tableBody.innerHTML = "<tr><td colspan='7' style='text-align:center; color:var(--text-muted);'>No loan requests submitted.</td></tr>";
            return;
        }

        loansData.forEach(l => {
            let badgeClass = "badge-pending";
            if (l.status === 'APPROVED') badgeClass = "badge-approved";
            if (l.status === 'REJECTED') badgeClass = "badge-rejected";

            const row = document.createElement("tr");
            row.innerHTML = `
                <td>LN-${l.id}</td>
                <td>₹${l.amount.toFixed(2)}</td>
                <td>${l.interestRate.toFixed(2)}%</td>
                <td>${l.tenureMonths} Mos</td>
                <td style="font-weight:600;">₹${l.monthlyEmi.toFixed(2)}/mo</td>
                <td>${l.purpose}</td>
                <td><span class="badge-status ${badgeClass}">${l.status}</span></td>
            `;
            tableBody.appendChild(row);
        });
    } catch (e) {
        console.error("Loans load failed", e);
    }
}

async function submitApplyLoan(e) {
    e.preventDefault();
    const accountNumber = document.getElementById("loanCreditAcc").value;
    const amount = document.getElementById("loanAmountSlider").value;
    const tenureMonths = document.getElementById("loanTenureSlider").value;
    const purpose = document.getElementById("loanPurpose").value;

    try {
        const response = await fetch("/api/customer/loans", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ accountNumber, amount, tenureMonths, purpose })
        });

        const data = await response.json();
        if (response.ok) {
            showAlert("Loan application submitted successfully!");
            document.getElementById("loanPurpose").value = "";
            loadLoans();
        } else {
            showAlert(data.error || "Application failed", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

/* --- Statement Retrieval --- */
async function populateStatementAccounts() {
    try {
        const response = await fetch("/api/customer/accounts");
        if (!response.ok) return;
        const accounts = await response.json();
        
        const select = document.getElementById("stmtAccount");
        select.innerHTML = "";
        accounts.forEach(a => {
            select.innerHTML += `<option value="${a.accountNumber}">${a.accountNumber} (${a.accountType})</option>`;
        });
    } catch (e) {
        console.error("Accounts statement load error", e);
    }
}

let statementFetchedList = [];

async function fetchStatement(e) {
    e.preventDefault();
    const accountNumber = document.getElementById("stmtAccount").value;
    const startDate = document.getElementById("stmtStartDate").value;
    const endDate = document.getElementById("stmtEndDate").value;
    const type = document.getElementById("stmtType").value;

    try {
        const url = `/api/customer/transactions/statement?accountNumber=${accountNumber}&startDate=${startDate}&endDate=${endDate}&type=${type}`;
        const response = await fetch(url);
        if (!response.ok) {
            const data = await response.json();
            showAlert(data.error || "Failed to load statement", "danger");
            return;
        }

        const data = await response.json();
        statementFetchedList = data;
        
        const listDiv = document.getElementById("statementList");
        listDiv.innerHTML = "";
        
        if (data.length === 0) {
            listDiv.innerHTML = "<tr><td colspan='4' style='text-align:center; color:var(--text-muted);'>No matching transactions found in this period.</td></tr>";
            return;
        }

        data.forEach(tx => {
            const row = document.createElement("tr");
            
            // Format dates
            const d = new Date(tx.timestamp);
            const dateStr = d.toLocaleDateString() + " " + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
            
            let typeBadge = `<span class="tx-badge tx-badge-in">DEP</span>`;
            if (tx.transactionType === "WITHDRAWAL") {
                typeBadge = `<span class="tx-badge tx-badge-out">WDL</span>`;
            } else if (tx.transactionType === "TRANSFER") {
                const isOut = tx.sourceAccount && tx.sourceAccount.accountNumber === accountNumber;
                typeBadge = isOut ? `<span class="tx-badge tx-badge-out">XFER</span>` : `<span class="tx-badge tx-badge-in">XFER</span>`;
            }

            row.innerHTML = `
                <td>${typeBadge}</td>
                <td style="font-weight:600;">₹${tx.amount.toFixed(2)}</td>
                <td>${tx.description}</td>
                <td>${dateStr}</td>
            `;
            listDiv.appendChild(row);
        });
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

function printStatement() {
    const acc = document.getElementById("stmtAccount").value;
    if (!acc) return;
    if (statementFetchedList.length === 0) {
        alert("Please query transaction logs first before printing.");
        return;
    }
    
    const start = document.getElementById("stmtStartDate").value || "All Time";
    const end = document.getElementById("stmtEndDate").value || "Present";
    
    document.getElementById("printMeta").innerText = `Account: ${acc} | Range: ${start} to ${end} | Retrieved on ${new Date().toLocaleString()}`;
    
    const printContent = document.getElementById("printArea").innerHTML;
    const origContent = document.body.innerHTML;

    // Direct inline print overlay styles for paper printing
    const printWindow = window.open('', '', 'height=600,width=800');
    printWindow.document.write('<html><head><title>Account Statement</title>');
    printWindow.document.write('<style>');
    printWindow.document.write('body { font-family: monospace; padding: 2rem; color: #000; background: #fff; }');
    printWindow.document.write('table { width: 100%; border-collapse: collapse; margin-top: 1.5rem; }');
    printWindow.document.write('th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }');
    printWindow.document.write('th { background: #f2f2f2; }');
    printWindow.document.write('h2, h4 { margin: 0; text-align: center; }');
    printWindow.document.write('.tx-badge { font-weight: bold; text-transform: uppercase; }');
    printWindow.document.write('</style></head><body>');
    printWindow.document.write(printContent.replace('display: none;', 'display: block;')); // Show printable header
    printWindow.document.write('</body></html>');
    printWindow.document.close();
    printWindow.print();
}

/* --- Admin Panel --- */
function loadAdminPanel() {
    loadAdminLoans();
    loadAdminAtms();
    loadAdminUsers();
    loadAdminCardRequests();
    loadAdminFrozenCards();
}

async function loadAdminLoans() {
    try {
        const response = await fetch("/api/admin/loans/pending");
        if (!response.ok) return;
        const loans = await response.json();
        
        const listDiv = document.getElementById("adminLoansList");
        listDiv.innerHTML = "";
        
        if (loans.length === 0) {
            listDiv.innerHTML = "<tr><td colspan='8' style='text-align:center; color:var(--text-muted);'>No pending applications.</td></tr>";
            return;
        }

        loans.forEach(l => {
            const row = document.createElement("tr");
            row.innerHTML = `
                <td>LN-${l.id}</td>
                <td><b>${l.user.firstName} ${l.user.lastName}</b><br>${l.user.email}</td>
                <td>${l.account.accountNumber}</td>
                <td>₹${l.amount.toFixed(2)}</td>
                <td>${l.tenureMonths} months</td>
                <td>₹${l.monthlyEmi.toFixed(2)}</td>
                <td>${l.purpose}</td>
                <td>
                    <div style="display:flex; gap:0.3rem;">
                        <button class="btn btn-primary" style="padding:0.25rem 0.5rem; font-size:0.75rem; background:var(--success);" onclick="processLoan(${l.id}, 'approve')">Approve</button>
                        <button class="btn btn-danger" style="padding:0.25rem 0.5rem; font-size:0.75rem;" onclick="processLoan(${l.id}, 'reject')">Reject</button>
                    </div>
                </td>
            `;
            listDiv.appendChild(row);
        });
    } catch (e) {
        console.error("Admin pending loans failed", e);
    }
}

async function adminCheckBalance() {
    const acc = document.getElementById("adminLookupAcc").value;
    if (!acc) return;
    
    try {
        const response = await fetch(`/api/admin/accounts/${acc}`);
        const data = await response.json();
        
        const div = document.getElementById("adminLookupResult");
        div.style.display = "block";
        
        if (response.ok) {
            div.innerHTML = `
                <div style="color:var(--success); font-weight:700; margin-bottom:0.3rem;">Match Found:</div>
                <div>Holder Name: <b>${data.accountHolderName}</b></div>
                <div>Account Number: <b>${data.accountNumber}</b></div>
                <div>Account Type: <b>${data.accountType}</b></div>
                <div>Current Balance: <b style="color:var(--success); font-size:1rem;">₹${data.balance.toFixed(2)}</b></div>
                <div style="font-size:0.75rem; color:var(--text-muted); margin-top:0.2rem;">Linked User ID: ${data.user.id} | Email: ${data.user.email}</div>
            `;
        } else {
            div.innerHTML = `<div style="color:var(--danger); font-weight:600;">Error: ${data.error}</div>`;
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

async function submitAdminCash(e) {
    e.preventDefault();
    const accountNumber = document.getElementById("adminCashAcc").value;
    const amount = document.getElementById("adminCashAmount").value;
    const type = document.getElementById("adminCashType").value;
    const description = document.getElementById("adminCashDesc").value;

    const url = `/api/admin/transactions/${type}`;

    try {
        const response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ accountNumber, amount, description })
        });
        
        const data = await response.json();
        if (response.ok) {
            showAlert(`Cash ${type}ed successfully! Balance updated.`);
            document.getElementById("adminCashAmount").value = "";
            document.getElementById("adminCashDesc").value = "";
            if (document.getElementById("adminLookupAcc").value === accountNumber) {
                adminCheckBalance();
            }
        } else {
            showAlert(data.error || "Operation failed", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

async function processLoan(loanId, status) {
    const url = `/api/admin/loans/${loanId}/${status}`;
    try {
        const response = await fetch(url, { method: "POST" });
        if (response.ok) {
            showAlert(`Loan request ${status}ed successfully!`);
            loadAdminPanel();
        } else {
            const data = await response.json();
            showAlert(data.error || "Action failed", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

/* ==========================================
   NEW FRONTEND METHODS (PHASE 3)
   ========================================== */

// 1. Cash Flow Analytics calculation
function updateCashFlowAnalytics(txList) {
    let income = 0;
    let expense = 0;

    txList.forEach(tx => {
        let amt = tx.amount;
        if (tx.transactionType === "DEPOSIT") {
            income += amt;
        } else if (tx.transactionType === "WITHDRAWAL") {
            expense += amt;
        } else if (tx.transactionType === "TRANSFER") {
            const isSourceOwned = tx.sourceAccount && tx.sourceAccount.user && tx.sourceAccount.user.id === currentUser.userId;
            const isTargetOwned = tx.targetAccount && tx.targetAccount.user && tx.targetAccount.user.id === currentUser.userId;
            
            if (isSourceOwned && !isTargetOwned) {
                expense += amt;
            } else if (isTargetOwned && !isSourceOwned) {
                income += amt;
            }
        }
    });

    const net = income - expense;
    
    const chartIncomeVal = document.getElementById("chartIncomeVal");
    const chartExpenseVal = document.getElementById("chartExpenseVal");
    const chartNetVal = document.getElementById("chartNetVal");
    const chartIncomeBar = document.getElementById("chartIncomeBar");
    const chartExpenseBar = document.getElementById("chartExpenseBar");

    if (chartIncomeVal) chartIncomeVal.innerText = `₹${income.toFixed(2)}`;
    if (chartExpenseVal) chartExpenseVal.innerText = `₹${expense.toFixed(2)}`;
    if (chartNetVal) {
        chartNetVal.innerText = `${net >= 0 ? '+' : ''}₹${net.toFixed(2)}`;
        chartNetVal.style.color = net >= 0 ? "var(--success)" : "var(--danger)";
    }

    const total = income + expense;
    if (total > 0) {
        const incPct = (income / total) * 100;
        const expPct = (expense / total) * 100;
        if (chartIncomeBar) chartIncomeBar.style.width = `${incPct}%`;
        if (chartExpenseBar) chartExpenseBar.style.width = `${expPct}%`;
    } else {
        if (chartIncomeBar) chartIncomeBar.style.width = "50%";
        if (chartExpenseBar) chartExpenseBar.style.width = "50%";
    }
}

// 2. Client Side Transaction list filtering
function filterTransactionsList() {
    const input = document.getElementById("txSearchInput");
    const filter = input.value.toLowerCase();
    const tbody = document.getElementById("transactionsList");
    const trs = tbody.getElementsByTagName("tr");

    for (let i = 0; i < trs.length; i++) {
        const tds = trs[i].getElementsByTagName("td");
        if (tds.length >= 3) {
            const typeText = tds[0].innerText.toLowerCase();
            const amountText = tds[1].innerText.toLowerCase();
            const descText = tds[2].innerText.toLowerCase();
            
            if (typeText.includes(filter) || amountText.includes(filter) || descText.includes(filter)) {
                trs[i].style.display = "";
            } else {
                trs[i].style.display = "none";
            }
        }
    }
}

// 3. User Password Reset Post Request
async function submitChangePassword(e) {
    e.preventDefault();
    const currentPassword = document.getElementById("settingsCurrentPass").value;
    const newPassword = document.getElementById("settingsNewPass").value;
    const confirmPassword = document.getElementById("settingsConfirmNewPass").value;

    if (newPassword !== confirmPassword) {
        showAlert("New passwords do not match.", "danger");
        return;
    }

    try {
        const response = await fetch("/api/customer/profile/change-password", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ currentPassword, newPassword })
        });

        const data = await response.json();
        if (response.ok) {
            showAlert("Password updated successfully! Next login requires the new passcode.");
            document.getElementById("settingsCurrentPass").value = "";
            document.getElementById("settingsNewPass").value = "";
            document.getElementById("settingsConfirmNewPass").value = "";
        } else {
            showAlert(data.error || "Password reset failed", "danger");
        }
    } catch (err) {
        showAlert("Connection error", "danger");
    }
}

// 4. Fixed Deposit Liquidate Claim Request
async function claimFD(fdId) {
    if (!confirm("Are you sure you want to liquidate this Fixed Deposit? The maturity amount will be released to your linked account.")) return;
    try {
        const response = await fetch(`/api/customer/fd/${fdId}/claim`, { method: "POST" });
        const data = await response.json();
        if (response.ok) {
            showAlert(`Fixed Deposit liquidated! ₹${data.maturityAmount.toFixed(2)} credited back.`);
            loadFDs();
            loadDashboard(); // Updates cash flow chart and balance
        } else {
            showAlert(data.error || "Failed to claim FD", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

// 5. Admin ATM list loader
async function loadAdminAtms() {
    try {
        const response = await fetch("/api/admin/atms");
        if (!response.ok) return;
        const atms = await response.json();

        // Render admin tables
        const tableBody = document.getElementById("adminAtmsList");
        tableBody.innerHTML = "";
        
        const select = document.getElementById("replenishAtmSelect");
        select.innerHTML = "";

        atms.forEach(atm => {
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>ATM-${atm.id}</td>
                <td><b>${atm.atmCode}</b></td>
                <td>${atm.location}</td>
                <td style="color:var(--success); font-weight:600;">₹${atm.currentCashBalance.toFixed(2)}</td>
            `;
            tableBody.appendChild(tr);

            // Populate select dropdown options
            const opt = document.createElement("option");
            opt.value = atm.id;
            opt.text = `${atm.atmCode} - ${atm.location} (Bal: ₹${atm.currentCashBalance.toFixed(2)})`;
            select.add(opt);
        });
    } catch (e) {
        console.error("Admin load ATMs error", e);
    }
}

// 6. Admin ATM Cash Replenishment post handler
async function submitAdminAtmReplenish(e) {
    e.preventDefault();
    const id = document.getElementById("replenishAtmSelect").value;
    const amount = document.getElementById("replenishAtmAmount").value;

    try {
        const response = await fetch(`/api/admin/atms/${id}/replenish`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ amount })
        });
        
        if (response.ok) {
            showAlert("ATM cash drawer loaded successfully!");
            document.getElementById("replenishAtmAmount").value = "";
            loadAdminAtms();
        } else {
            const data = await response.json();
            showAlert(data.error || "Replenishment failed", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

// 7. Customer card requests loader
async function loadCardRequests() {
    try {
        const response = await fetch("/api/customer/cards/requests");
        if (!response.ok) return;
        const reqs = await response.json();
        
        const list = document.getElementById("cardRequestsHistoryList");
        list.innerHTML = "";
        
        if (reqs.length === 0) {
            list.innerHTML = "<tr><td colspan='4' style='text-align:center; color:var(--text-muted);'>No card requests found.</td></tr>";
            return;
        }

        reqs.forEach(r => {
            let badge = `<span class="badge" style="background:rgba(251,191,36,0.15); color:#fbbf24; padding:0.25rem 0.5rem; font-size:0.75rem; border-radius: var(--radius-sm); font-weight:600;">PENDING</span>`;
            if (r.status === 'APPROVED') {
                badge = `<span class="badge" style="background:rgba(16,185,129,0.15); color:#10b981; padding:0.25rem 0.5rem; font-size:0.75rem; border-radius: var(--radius-sm); font-weight:600;">APPROVED</span>`;
            } else if (r.status === 'REJECTED') {
                badge = `<span class="badge" style="background:rgba(239,68,68,0.15); color:#ef4444; padding:0.25rem 0.5rem; font-size:0.75rem; border-radius: var(--radius-sm); font-weight:600;">REJECTED</span>`;
            }
            
            list.innerHTML += `
                <tr>
                    <td>CR-${r.id}</td>
                    <td>${r.account.accountNumber}</td>
                    <td>${r.comments || 'No comments'}</td>
                    <td>${badge}</td>
                </tr>
            `;
        });
    } catch (e) {
        console.error("Requests load failed", e);
    }
}

// 8. Admin customer profiles loader
async function loadAdminUsers() {
    try {
        const response = await fetch("/api/admin/users");
        if (!response.ok) return;
        const users = await response.json();
        
        const list = document.getElementById("adminCustomerControlsList");
        list.innerHTML = "";
        
        users.forEach(u => {
            let badge = `<span class="badge" style="background:rgba(16,185,129,0.15); color:#10b981; padding:0.25rem 0.5rem; font-size:0.75rem; border-radius: var(--radius-sm); font-weight:600;">ACTIVE</span>`;
            if (!u.isActive) {
                badge = `<span class="badge" style="background:rgba(239,68,68,0.15); color:#ef4444; padding:0.25rem 0.5rem; font-size:0.75rem; border-radius: var(--radius-sm); font-weight:600;">LOCKED/FROZEN</span>`;
            }
            
            const btn = u.isActive 
                ? `<button class="btn btn-danger" style="padding:0.25rem 0.5rem; font-size:0.75rem;" onclick="toggleUserStatus(${u.id}, false)">Freeze Access</button>`
                : `<button class="btn btn-primary" style="padding:0.25rem 0.5rem; font-size:0.75rem; background:var(--success);" onclick="toggleUserStatus(${u.id}, true)">Unfreeze Access</button>`;
            
            list.innerHTML += `
                <tr>
                    <td>USR-${u.id}</td>
                    <td><b>${u.firstName} ${u.lastName}</b></td>
                    <td>${u.email}</td>
                    <td>${u.role}</td>
                    <td>${badge}</td>
                    <td>${btn}</td>
                </tr>
            `;
        });
    } catch (e) {
        console.error("Admin load users error", e);
    }
}

// 9. Admin toggle active status handler
async function toggleUserStatus(userId, active) {
    try {
        const response = await fetch(`/api/admin/users/${userId}/toggle-status`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ active })
        });
        
        if (response.ok) {
            showAlert("Customer access profile updated!");
            loadAdminUsers();
        } else {
            const data = await response.json();
            showAlert(data.error || "Failed to update profile status", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

// 10. Admin card requests loader
async function loadAdminCardRequests() {
    try {
        const response = await fetch("/api/admin/cards/requests/pending");
        if (!response.ok) return;
        const requests = await response.json();
        
        const list = document.getElementById("adminCardRequestsList");
        list.innerHTML = "";
        
        if (requests.length === 0) {
            list.innerHTML = "<tr><td colspan='5' style='text-align:center; color:var(--text-muted);'>No pending applications.</td></tr>";
            return;
        }

        requests.forEach(r => {
            list.innerHTML += `
                <tr>
                    <td>CR-${r.id}</td>
                    <td><b>${r.user.firstName} ${r.user.lastName}</b><br>${r.user.email}</td>
                    <td>${r.account.accountNumber}</td>
                    <td>${r.comments || 'No comment provided'}</td>
                    <td>
                        <div style="display:flex; gap:0.3rem;">
                            <button class="btn btn-primary" style="padding:0.25rem 0.5rem; font-size:0.75rem; background:var(--success);" onclick="processCardRequest(${r.id}, 'approve')">Approve</button>
                            <button class="btn btn-danger" style="padding:0.25rem 0.5rem; font-size:0.75rem;" onclick="processCardRequest(${r.id}, 'reject')">Reject</button>
                        </div>
                    </td>
                </tr>
            `;
        });
    } catch (e) {
        console.error("Admin load requests error", e);
    }
}

// 11. Admin card request processor
async function processCardRequest(requestId, action) {
    try {
        const response = await fetch(`/api/admin/cards/requests/${requestId}/${action}`, {
            method: "POST"
        });
        if (response.ok) {
            showAlert(`Card application ${action}ed successfully!`);
            loadAdminCardRequests();
            loadAdminFrozenCards();
        } else {
            const data = await response.json();
            showAlert(data.error || "Action failed", "danger");
        }
    } catch (e) {
        showAlert("Connection error", "danger");
    }
}

// 12. Admin frozen cards monitor loader
async function loadAdminFrozenCards() {
    try {
        const response = await fetch("/api/admin/cards/frozen");
        if (!response.ok) return;
        const cards = await response.json();
        
        const list = document.getElementById("adminFrozenCardsList");
        list.innerHTML = "";
        
        if (cards.length === 0) {
            list.innerHTML = "<tr><td colspan='4' style='text-align:center; color:var(--text-muted);'>No cards currently frozen.</td></tr>";
            return;
        }

        cards.forEach(c => {
            list.innerHTML += `
                <tr>
                    <td><b>${c.cardNumber.replace(/(.{4})/g, '$1 ').trim()}</b></td>
                    <td>${c.account.accountNumber}</td>
                    <td>${c.account.accountHolderName}</td>
                    <td style="color:var(--danger); font-style:italic;">${c.freezeComments || 'No comment provided'}</td>
                </tr>
            `;
        });
    } catch (e) {
        console.error("Admin load frozen cards error", e);
    }
}



