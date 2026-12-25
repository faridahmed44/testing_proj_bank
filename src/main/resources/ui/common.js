const USERS = {
    "ACC-1001": {clientName:"John Doe", accountNumber:"123456789", status:"Verified",   pass:"pass123", role:"Client"},
    "ACC-1002": {clientName:"Sara Doe", accountNumber:"223456789", status:"Suspended",  pass:"pass123", role:"Client"},
    "ACC-1003": {clientName:"Omar Doe", accountNumber:"323456789", status:"Closed",     pass:"pass123", role:"Client"},
    "ACC-1004": {clientName:"Mona Doe", accountNumber:"423456789", status:"Unverified", pass:"pass123", role:"Client"},
    "ACC-1005": {clientName:"Ali Doe", accountNumber:"987654321", status:"Verified",   pass:"pass123", role:"Client"}, //Adds account 987654321, which the transfer tests send to
    "ACC-9001": {clientName:"Admin", pass:"admin123", role:"Administrator"}
};
const $ = id => document.getElementById(id);
function show(text) { $("msg").textContent = text; }
function getStatus(id) { return localStorage.getItem("status:" + id) || USERS[id].status; }
function getLog(id) { return JSON.parse(localStorage.getItem("log:" + id) || "[]"); }
// Saved balance wins; fallback only seeds an account with no transactions yet
function getBalance(id, fallback) { return parseFloat(localStorage.getItem("balance:" + id) ?? fallback ?? "1000"); }
function setBalance(id, value) { localStorage.setItem("balance:" + id, (Math.round(value * 100) / 100).toString()); }
function addLog(id, entry) { localStorage.setItem("log:" + id, JSON.stringify(getLog(id).concat(entry))); }
function parseAmount(raw) { const n = Number(raw); return /^-?\d+(\.\d{1,2})?$/.test(raw.trim()) && Number.isFinite(n) ? n : null; }
const COLORS = {Verified:"green", Suspended:"orange", Closed:"red"};