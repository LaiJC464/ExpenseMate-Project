const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = 3000;

app.use(cors());
app.use(express.json());

// Log incoming requests
app.use((req, res, next) => {
    console.log("Request received:", req.method, req.url);
    next();
});

// Expense storage
const DATA_FILE = path.join(__dirname, 'expenses.json');

let expenses = [];

if (fs.existsSync(DATA_FILE)) {
    expenses = JSON.parse(fs.readFileSync(DATA_FILE, 'utf8'));
}

function saveExpenses() {
    fs.writeFileSync(DATA_FILE, JSON.stringify(expenses, null, 2));
}

// Serve browser client
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, '..', 'index.html'));
});

// Get all expenses
app.get('/api/expenses', (req, res) => {
    let result = expenses;

    if (req.query.category) {
        result = result.filter(e => e.category === req.query.category);
    }

    if (req.query.date) {
        result = result.filter(e => e.date === req.query.date);
    }

    res.json({ success: true, expenses: result });
});

// Create expense
app.post('/api/expenses', (req, res) => {
    const { description, amount, category, date } = req.body;

    if (!description || amount === undefined || !category || !date) {
        return res.status(400).json({ success: false, message: 'Missing fields' });
    }

    const expense = {
        id: Date.now(),
        description,
        amount: Number(amount),
        category,
        date
    };

    expenses.push(expense);
    saveExpenses();

    res.json({
        success: true,
        message: 'Expense created successfully',
        expenseId: expense.id
    });
});

// Update expense
app.put('/api/expenses/:id', (req, res) => {
    const expense = expenses.find(e => e.id === Number(req.params.id));

    if (!expense) {
        return res.status(404).json({ success: false, message: 'Expense not found' });
    }

    Object.assign(expense, req.body);
    saveExpenses();

    res.json({ success: true, message: 'Expense updated successfully' });
});

// Delete expense
app.delete('/api/expenses/:id', (req, res) => {
    const index = expenses.findIndex(e => e.id === Number(req.params.id));

    if (index === -1) {
        return res.status(404).json({ success: false, message: 'Expense not found' });
    }

    expenses.splice(index, 1);
    saveExpenses();

    res.json({ success: true, message: 'Expense deleted successfully' });
});

// Monthly summary
app.get('/api/expenses/summary', (req, res) => {
    const month = req.query.month;

    if (!month) {
        return res.status(400).json({ success: false, message: 'Month is required (YYYY-MM)' });
    }

    const monthlyExpenses = expenses.filter(e => e.date.startsWith(month));
    const categories = {};

    monthlyExpenses.forEach(e => {
        categories[e.category] = (categories[e.category] || 0) + e.amount;
    });

    const total = monthlyExpenses.reduce((sum, e) => sum + e.amount, 0);

    res.json({
        success: true,
        month,
        total,
        categories
    });
});

// Start server
app.listen(PORT, '0.0.0.0', () => {
    console.log(`ExpenseMate server running at http://127.0.0.1:${PORT}`);
});