import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { ClipboardPlus, PackagePlus, Pill, Plus, RefreshCcw, Send, Trash2 } from 'lucide-react';
import './styles.css';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const emptyItem = () => ({
  medicineName: 'Paracetamol',
  dosage: '1 tablet after food',
  quantity: 1,
});

function App() {
  const [medicines, setMedicines] = useState([]);
  const [status, setStatus] = useState({ type: 'idle', text: 'Backend ready when API is running.' });
  const [summary, setSummary] = useState('');
  const [medicineForm, setMedicineForm] = useState({
    name: '',
    category: 'Tablet',
    strength: '',
    price: 0,
    stockQuantity: 0,
  });
  const [form, setForm] = useState({
    prescriptionId: `RX-${Math.floor(100 + Math.random() * 900)}`,
    doctorId: 'D-501',
    doctorName: 'Meera Rao',
    specialization: 'General Medicine',
    patientId: 'P-1001',
    patientName: 'Rahul Verma',
    patientAge: 32,
    items: [emptyItem()],
  });

  const totalStock = useMemo(
    () => medicines.reduce((sum, medicine) => sum + Number(medicine.stockQuantity || 0), 0),
    [medicines],
  );

  useEffect(() => {
    loadMedicines();
  }, []);

  async function loadMedicines(showStatus = true) {
    try {
      const response = await fetch(`${API_URL}/api/medicines`);
      if (!response.ok) {
        throw new Error('Could not load inventory.');
      }
      setMedicines(await response.json());
      if (showStatus) {
        setStatus({ type: 'success', text: 'Inventory synced from pharmacy backend.' });
      }
    } catch (error) {
      setStatus({ type: 'error', text: `${error.message} Start the Java API on port 8080.` });
    }
  }

  async function submitPrescription(event) {
    event.preventDefault();
    setStatus({ type: 'idle', text: 'Processing prescription...' });

    try {
      const response = await fetch(`${API_URL}/api/prescriptions`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...form,
          patientAge: Number(form.patientAge),
          items: form.items.map((item) => ({
            ...item,
            quantity: Number(item.quantity),
          })),
        }),
      });
      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.error || 'Prescription failed.');
      }
      setSummary(data.summary);
      setStatus({ type: 'success', text: data.message });
      await loadMedicines(false);
    } catch (error) {
      setStatus({ type: 'error', text: error.message });
    }
  }

  async function resetDemo() {
    try {
      const response = await fetch(`${API_URL}/api/demo/reset`, { method: 'POST' });
      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.error || 'Reset failed.');
      }
      setSummary('');
      setStatus({ type: 'success', text: data.message });
      await loadMedicines(false);
    } catch (error) {
      setStatus({ type: 'error', text: error.message });
    }
  }

  async function submitMedicine(event) {
    event.preventDefault();
    setStatus({ type: 'idle', text: 'Adding medicine to inventory...' });

    try {
      const response = await fetch(`${API_URL}/api/medicines`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...medicineForm,
          price: Number(medicineForm.price),
          stockQuantity: Number(medicineForm.stockQuantity),
        }),
      });
      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.error || 'Could not add medicine.');
      }

      setMedicineForm({
        name: '',
        category: 'Tablet',
        strength: '',
        price: 0,
        stockQuantity: 0,
      });
      setStatus({ type: 'success', text: `${data.name} saved with id ${data.medicineId}.` });
      await loadMedicines(false);
    } catch (error) {
      setStatus({ type: 'error', text: error.message });
    }
  }

  function updateField(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function updateMedicineField(field, value) {
    setMedicineForm((current) => ({ ...current, [field]: value }));
  }

  function updateItem(index, field, value) {
    setForm((current) => ({
      ...current,
      items: current.items.map((item, itemIndex) => (
        itemIndex === index ? { ...item, [field]: value } : item
      )),
    }));
  }

  function addItem() {
    setForm((current) => ({ ...current, items: [...current.items, emptyItem()] }));
  }

  function removeItem(index) {
    setForm((current) => ({
      ...current,
      items: current.items.length === 1
        ? current.items
        : current.items.filter((_, itemIndex) => itemIndex !== index),
    }));
  }

  return (
    <main className="app">
      <header className="topbar">
        <div>
          <p className="eyebrow">Hospital Pharmacy</p>
          <h1>Digital Prescription Desk</h1>
        </div>
        <div className="metrics">
          <div>
            <span>{medicines.length}</span>
            <small>Medicines</small>
          </div>
          <div>
            <span>{totalStock}</span>
            <small>Total Stock</small>
          </div>
        </div>
      </header>

      <section className={`notice ${status.type}`}>
        <ClipboardPlus size={18} />
        <span>{status.text}</span>
      </section>

      <div className="workspace">
        <section className="panel">
          <div className="section-title">
            <Pill size={20} />
            <h2>Create Prescription</h2>
          </div>

          <form onSubmit={submitPrescription} className="form">
            <div className="grid two">
              <label>
                Prescription ID
                <input value={form.prescriptionId} onChange={(event) => updateField('prescriptionId', event.target.value)} />
              </label>
              <label>
                Specialization
                <input value={form.specialization} onChange={(event) => updateField('specialization', event.target.value)} />
              </label>
            </div>

            <div className="grid two">
              <label>
                Doctor Name
                <input value={form.doctorName} onChange={(event) => updateField('doctorName', event.target.value)} />
              </label>
              <label>
                Doctor ID
                <input value={form.doctorId} onChange={(event) => updateField('doctorId', event.target.value)} />
              </label>
            </div>

            <div className="grid three">
              <label>
                Patient Name
                <input value={form.patientName} onChange={(event) => updateField('patientName', event.target.value)} />
              </label>
              <label>
                Patient ID
                <input value={form.patientId} onChange={(event) => updateField('patientId', event.target.value)} />
              </label>
              <label>
                Age
                <input type="number" min="1" value={form.patientAge} onChange={(event) => updateField('patientAge', event.target.value)} />
              </label>
            </div>

            <div className="medicine-list">
              {form.items.map((item, index) => (
                <div className="medicine-row" key={`${index}-${item.medicineName}`}>
                  <label>
                    Medicine
                    <select value={item.medicineName} onChange={(event) => updateItem(index, 'medicineName', event.target.value)}>
                      {medicines.map((medicine) => (
                        <option key={medicine.medicineId} value={medicine.name}>
                          {medicine.name}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label>
                    Dosage
                    <input value={item.dosage} onChange={(event) => updateItem(index, 'dosage', event.target.value)} />
                  </label>
                  <label>
                    Qty
                    <input type="number" min="1" value={item.quantity} onChange={(event) => updateItem(index, 'quantity', event.target.value)} />
                  </label>
                  <button type="button" className="icon-button danger" onClick={() => removeItem(index)} aria-label="Remove medicine">
                    <Trash2 size={18} />
                  </button>
                </div>
              ))}
            </div>

            <div className="actions">
              <button type="button" className="secondary" onClick={addItem}>
                <Plus size={18} />
                Add Medicine
              </button>
              <button type="submit" className="primary">
                <Send size={18} />
                Process
              </button>
            </div>
          </form>
        </section>

        <aside className="panel">
          <div className="section-title split">
            <div>
              <p className="eyebrow">Live Stock</p>
              <h2>Inventory</h2>
            </div>
            <button type="button" className="icon-button" onClick={loadMedicines} aria-label="Refresh inventory">
              <RefreshCcw size={18} />
            </button>
          </div>

          <div className="inventory">
            {medicines.map((medicine) => (
              <div className="stock-row" key={medicine.medicineId}>
                <div>
                  <strong>{medicine.name}</strong>
                  <span>{medicine.category} / {medicine.strength} / Rs. {medicine.price}</span>
                </div>
                <b className={medicine.stockQuantity < 5 ? 'low' : ''}>{medicine.stockQuantity}</b>
              </div>
            ))}
          </div>

          <button type="button" className="secondary full" onClick={resetDemo}>
            <RefreshCcw size={18} />
            Reset Demo Stock
          </button>
        </aside>
      </div>

      <section className="add-medicine-band">
        <div className="panel">
          <div className="section-title">
            <PackagePlus size={20} />
            <h2>Add Medicine to Inventory</h2>
          </div>

          <form onSubmit={submitMedicine} className="form">
            <div className="grid medicine-entry">
              <label>
                Medicine Name
                <input
                  value={medicineForm.name}
                  onChange={(event) => updateMedicineField('name', event.target.value)}
                  placeholder="Azithromycin"
                />
              </label>
              <label>
                Category
                <select
                  value={medicineForm.category}
                  onChange={(event) => updateMedicineField('category', event.target.value)}
                >
                  <option value="Tablet">Tablet</option>
                  <option value="Syrup">Syrup</option>
                  <option value="Injection">Injection</option>
                </select>
              </label>
              <label>
                Strength
                <input
                  value={medicineForm.strength}
                  onChange={(event) => updateMedicineField('strength', event.target.value)}
                  placeholder="500mg"
                />
              </label>
              <label>
                Price
                <input
                  type="number"
                  min="0"
                  step="0.01"
                  value={medicineForm.price}
                  onChange={(event) => updateMedicineField('price', event.target.value)}
                />
              </label>
              <label>
                Stock
                <input
                  type="number"
                  min="0"
                  value={medicineForm.stockQuantity}
                  onChange={(event) => updateMedicineField('stockQuantity', event.target.value)}
                />
              </label>
              <button type="submit" className="primary">
                <PackagePlus size={18} />
                Save Medicine
              </button>
            </div>
          </form>
        </div>
      </section>

      {summary && (
        <section className="summary">
          <h2>Printable Summary</h2>
          <pre>{summary}</pre>
        </section>
      )}
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
