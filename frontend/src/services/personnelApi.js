
export async function getPersonnel(signal) {
    const response = await fetch("/api/personnel", { signal });

    if (!response.ok) {
        throw new Error(`Personnel request failed: ${response.status}`);
    }

    return response.json();
}

export async function getPendingEmployees(signal) {
    const response = await fetch("/api/personnel/pending", { signal });

    if (!response.ok) {
        throw new Error(`Sync status request failed: ${response.status}`);
    }

    return response.json();
}

export async function updatePersonnel(employeeNumber, data) {
    const response = await fetch(`/api/personnel/${employeeNumber}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(data),
    });

    if (!response.ok) {
        throw new Error(`Update failed: ${response.status}`);
    }
}
