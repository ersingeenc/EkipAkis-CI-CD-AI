const API_URL =
    import.meta.env.VITE_API_URL ||
    'http://localhost:8080'


export async function apiRequest(
    endpoint,
    options = {}
) {
    const token =
        localStorage.getItem('token')

    const headers = {
        ...options.headers
    }

    if (
        options.body &&
        !(options.body instanceof FormData)
    ) {
        headers['Content-Type'] =
            'application/json'
    }

    if (token) {
        headers.Authorization =
            `Bearer ${token}`
    }

    const response =
        await fetch(
            `${API_URL}${endpoint}`,
            {
                ...options,
                headers
            }
        )

    if (response.status === 204) {
        return null
    }

    let data = null

    const contentType =
        response.headers.get(
            'content-type'
        )

    if (
        contentType &&
        contentType.includes(
            'application/json'
        )
    ) {
        data =
            await response.json()
    }

    if (!response.ok) {

        let message =
            `İşlem başarısız. HTTP ${response.status}`

        if (data?.message) {
            message =
                data.message
        }

        if (
            response.status === 401
        ) {
            message =
                'Oturum doğrulanamadı. JWT token veya Gateway ayarlarını kontrol edin.'
        }

        if (
            response.status === 403
        ) {
            message =
                'Bu işlemi yapmaya yetkiniz bulunmuyor.'
        }

        const error =
            new Error(message)

        error.status =
            response.status

        error.data =
            data

        throw error
    }

    return data
}


/* =========================
   AUTH
========================= */

export function loginRequest(
    email,
    password
) {
    return apiRequest(
        '/auth/login',
        {
            method: 'POST',

            body: JSON.stringify({
                email,
                password
            })
        }
    )
}


export function registerRequest(
    name,
    email,
    password
) {
    return apiRequest(
        '/auth/register',
        {
            method: 'POST',

            body: JSON.stringify({
                name,
                email,
                password
            })
        }
    )
}


/* =========================
   WORKSPACE
========================= */

export function getAllWorkspaces() {
    return apiRequest(
        '/workspaces'
    )
}


export function getUserWorkspaces(
    userId
) {
    return apiRequest(
        `/workspaces/user/${userId}`
    )
}


export function getWorkspace(
    workspaceId
) {
    return apiRequest(
        `/workspaces/${workspaceId}`
    )
}


export function getWorkspaceMembers(
    workspaceId
) {
    return apiRequest(
        `/workspaces/${workspaceId}/members`
    )
}


export function createWorkspace(
    data
) {
    return apiRequest(
        '/workspaces',
        {
            method: 'POST',
            body: JSON.stringify(data)
        }
    )
}


export function updateWorkspace(
    workspaceId,
    data
) {
    return apiRequest(
        `/workspaces/${workspaceId}`,
        {
            method: 'PUT',
            body: JSON.stringify(data)
        }
    )
}


export function addWorkspaceMember(
    workspaceId,
    data
) {
    return apiRequest(
        `/workspaces/${workspaceId}/members`,
        {
            method: 'POST',
            body: JSON.stringify(data)
        }
    )
}


export function updateWorkspaceMemberRole(
    workspaceId,
    userId,
    role
) {
    return apiRequest(
        `/workspaces/${workspaceId}/members/${userId}/role`,
        {
            method: 'PATCH',

            body: JSON.stringify({
                role
            })
        }
    )
}


export function removeWorkspaceMember(
    workspaceId,
    userId
) {
    return apiRequest(
        `/workspaces/${workspaceId}/members/${userId}`,
        {
            method: 'DELETE'
        }
    )
}


/* =========================
   DASHBOARD
========================= */

export function getDashboardSummary(
    workspaceId
) {
    return apiRequest(
        `/dashboard/workspace/${workspaceId}`
    )
}


/* =========================
   TASK
========================= */

export function getWorkspaceTasks(
    workspaceId
) {
    return apiRequest(
        `/tasks/workspace/${workspaceId}`
    )
}


export function createTask(
    data
) {
    return apiRequest(
        '/tasks',
        {
            method: 'POST',
            body: JSON.stringify(data)
        }
    )
}


export function updateTaskStatus(
    taskId,
    status
) {
    return apiRequest(
        `/tasks/${taskId}/status`,
        {
            method: 'PATCH',

            body: JSON.stringify({
                status
            })
        }
    )
}


export function deleteTask(
    taskId
) {
    return apiRequest(
        `/tasks/${taskId}`,
        {
            method: 'DELETE'
        }
    )
}


export function getTaskComments(
    taskId
) {
    return apiRequest(
        `/tasks/${taskId}/comments`
    )
}


export function createTaskComment(
    taskId,
    content
) {
    return apiRequest(
        `/tasks/${taskId}/comments`,
        {
            method: 'POST',

            body: JSON.stringify({
                content
            })
        }
    )
}


export function getTaskHistory(
    taskId
) {
    return apiRequest(
        `/tasks/${taskId}/history`
    )
}


/* =========================
   STATUS
========================= */

export function getWorkspaceStatuses(
    workspaceId
) {
    return apiRequest(
        `/statuses/workspace/${workspaceId}`
    )
}


export function createWorkStatus(
    data
) {
    return apiRequest(
        '/statuses',
        {
            method: 'POST',
            body: JSON.stringify(data)
        }
    )
}


export function deleteWorkStatus(
    statusId
) {
    return apiRequest(
        `/statuses/${statusId}`,
        {
            method: 'DELETE'
        }
    )
}


/* =========================
   BLOCKER
========================= */

export function getWorkspaceBlockers(
    workspaceId
) {
    return apiRequest(
        `/blockers/workspace/${workspaceId}`
    )
}


export function createBlocker(
    data
) {
    return apiRequest(
        '/blockers',
        {
            method: 'POST',
            body: JSON.stringify(data)
        }
    )
}


export function updateBlockerStatus(
    blockerId,
    status
) {
    return apiRequest(
        `/blockers/${blockerId}/status`,
        {
            method: 'PATCH',

            body: JSON.stringify({
                status
            })
        }
    )
}


export function deleteBlocker(
    blockerId
) {
    return apiRequest(
        `/blockers/${blockerId}`,
        {
            method: 'DELETE'
        }
    )
}