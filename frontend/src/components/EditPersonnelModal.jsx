
import { useState } from "react";

export default function EditPersonnelModal({
                                               employee,
                                               onClose,
                                               onSave,
                                           }) {
    const [salary, setSalary] = useState(String(employee.salary));
    const [commission, setCommission] = useState(
        employee.commission === null
            ? ""
            : String(employee.commission)
    );
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");

    async function handleSubmit(event) {
        event.preventDefault();
        setError("");

        const newSalary = Number(salary);
        const newCommission =
            commission.trim() === "" ? null : Number(commission);

        if (
            !Number.isSafeInteger(newSalary) ||
            newSalary < 0 ||
            (
                newCommission !== null &&
                (!Number.isSafeInteger(newCommission) || newCommission < 0)
            )
        ) {
            setError("Enter valid non-negative integer values.");
            return;
        }

        setSaving(true);

        try {
            await onSave(employee.employeeNumber, {
                salary: newSalary,
                commission: newCommission,
            });
        } catch (err) {
            setError(err.message);
            setSaving(false);
        }
    }

    return (
        <div className="modal-overlay">
            <div className="modal-card" role="dialog" aria-modal="true">
                <div className="modal-header">
                    <h2>Edit Personnel</h2>
                    <button
                        type="button"
                        className="close-button"
                        onClick={onClose}
                        disabled={saving}
                        aria-label="Close"
                    >
                        ×
                    </button>
                </div>

                <p className="modal-description">
                    {employee.employeeName} — #{employee.employeeNumber}
                </p>

                <form onSubmit={handleSubmit}>
                    <label className="form-label" htmlFor="salary">
                        Salary
                    </label>
                    <input
                        id="salary"
                        type="number"
                        min="0"
                        step="1"
                        required
                        value={salary}
                        onChange={(event) => setSalary(event.target.value)}
                    />

                    <label className="form-label" htmlFor="commission">
                        Commission
                    </label>
                    <input
                        id="commission"
                        type="number"
                        min="0"
                        step="1"
                        placeholder="NULL"
                        value={commission}
                        onChange={(event) => setCommission(event.target.value)}
                    />

                    <p className="form-hint">
                        Leave commission empty to store NULL.
                    </p>

                    {error && <p className="error-message">{error}</p>}

                    <div className="modal-actions">
                        <button
                            type="button"
                            className="cancel-button"
                            onClick={onClose}
                            disabled={saving}
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            className="save-button"
                            disabled={saving}
                        >
                            {saving ? "Saving..." : "Save Changes"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}
