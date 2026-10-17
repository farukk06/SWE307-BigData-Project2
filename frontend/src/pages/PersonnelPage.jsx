
import { useCallback, useEffect, useState } from "react";

import {
    getPersonnel,
    getPendingEmployees,
    updatePersonnel,
} from "../services/personnelApi";

import EditPersonnelModal from "../components/EditPersonnelModal";

export default function PersonnelPage() {
    const [personnel, setPersonnel] = useState([]);
    const [pendingIds, setPendingIds] = useState(new Set());
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [editingEmployee, setEditingEmployee] = useState(null);

    const loadData = useCallback(async (signal) => {
        const [employees, pending] = await Promise.all([
            getPersonnel(signal),
            getPendingEmployees(signal),
        ]);

        if (signal?.aborted) return;

        setPersonnel(employees);
        setPendingIds(new Set(pending));
    }, []);

    useEffect(() => {
        const controller = new AbortController();
        let requestRunning = false;

        async function refresh() {
            if (requestRunning) return;
            requestRunning = true;

            try {
                await loadData(controller.signal);
                setError(null);
            } catch (err) {
                if (err.name !== "AbortError") {
                    setError(err.message);
                }
            } finally {
                requestRunning = false;

                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            }
        }

        refresh();

        // Refresh values and sync status every 3 seconds.
        const interval = setInterval(refresh, 3000);

        return () => {
            controller.abort();
            clearInterval(interval);
        };
    }, [loadData]);

    async function handleSave(employeeNumber, data) {
        await updatePersonnel(employeeNumber, data);

        // Show the accepted change immediately.
        setPersonnel((previous) =>
            previous.map((employee) =>
                employee.employeeNumber === employeeNumber
                    ? {
                        ...employee,
                        salary: data.salary,
                        commission: data.commission,
                    }
                    : employee
            )
        );

        setPendingIds((previous) => {
            const updated = new Set(previous);
            updated.add(String(employeeNumber));
            return updated;
        });

        setEditingEmployee(null);

        // Sync the UI with the actual backend state.
        try {
            await loadData();
            setError(null);
        } catch (err) {
            setError(err.message);
        }
    }

    return (
        <main className="page">
            <div className="page-header">
                <h1>Personnel Management</h1>
                <p>
                    Employee information, Redis caching and MySQL synchronization.
                </p>
            </div>

            <section className="panel">
                <div className="table-header">
                    <h2>Employees</h2>

                    <div className="table-summary">
            <span className="count-badge">
              {personnel.length} employees
            </span>

                        <span className="pending-count">
              {pendingIds.size} pending
            </span>
                    </div>
                </div>

                {loading && <p>Loading personnel...</p>}

                {error && (
                    <p className="error-message">
                        Failed to refresh data: {error}
                    </p>
                )}

                {!loading && personnel.length > 0 && (
                    <div className="table-container">
                        <table className="personnel-table">
                            <thead>
                            <tr>
                                <th>Photo</th>
                                <th>Employee No</th>
                                <th>Name</th>
                                <th>Job</th>
                                <th>Manager</th>
                                <th>Salary</th>
                                <th>Commission</th>
                                <th>Department</th>
                                <th>Sync Status</th>
                                <th>Actions</th>
                            </tr>
                            </thead>

                            <tbody>
                            {personnel.map((employee) => {
                                const isPending = pendingIds.has(
                                    String(employee.employeeNumber)
                                );

                                return (
                                    <tr key={employee.employeeNumber}>
                                        <td>
                                            <img
                                                src={`/api/personnel/${employee.employeeNumber}/image`}
                                                alt={`${employee.employeeName} profile`}
                                                className="employee-photo"
                                                loading="lazy"
                                            />
                                        </td>

                                        <td>{employee.employeeNumber}</td>

                                        <td className="employee-name">
                                            {employee.employeeName}
                                        </td>

                                        <td>{employee.job}</td>

                                        <td>{employee.managerName ?? "—"}</td>

                                        <td>
                                            {employee.salary.toLocaleString("en-US")}
                                        </td>

                                        <td>
                                            {employee.commission === null
                                                ? "—"
                                                : employee.commission.toLocaleString("en-US")}
                                        </td>

                                        <td>{employee.departmentName ?? "—"}</td>

                                        <td>
                        <span
                            className={
                                isPending
                                    ? "sync-badge pending"
                                    : "sync-badge synced"
                            }
                        >
                          {isPending ? "Pending Sync" : "Synced"}
                        </span>
                                        </td>

                                        <td>
                                            <button
                                                className="edit-button"
                                                onClick={() => setEditingEmployee(employee)}
                                            >
                                                Edit
                                            </button>
                                        </td>
                                    </tr>
                                );
                            })}
                            </tbody>
                        </table>
                    </div>
                )}

                {!loading && !error && personnel.length === 0 && (
                    <p>No employees found.</p>
                )}
            </section>

            {editingEmployee && (
                <EditPersonnelModal
                    employee={editingEmployee}
                    onClose={() => setEditingEmployee(null)}
                    onSave={handleSave}
                />
            )}
        </main>
    );
}
