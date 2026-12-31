import {
    createContext,
    useContext,
    useEffect,
    useMemo,
    useState
} from 'react'

import {
    getAllWorkspaces,
    getUserWorkspaces
} from '../services/api'

import {
    useAuth
} from './AuthContext'


const WorkspaceContext =
    createContext(null)


export function WorkspaceProvider({
                                      children
                                  }) {
    const {
        user,
        isAuthenticated
    } = useAuth()

    const [
        workspaces,
        setWorkspaces
    ] = useState([])

    const [
        selectedWorkspaceId,
        setSelectedWorkspaceIdState
    ] = useState(null)

    const [
        loading,
        setLoading
    ] = useState(false)

    const [
        error,
        setError
    ] = useState('')


    async function refreshWorkspaces() {

        if (
            !isAuthenticated ||
            !user
        ) {
            setWorkspaces([])
            return
        }

        setLoading(true)
        setError('')

        try {

            let data

            if (
                user.role ===
                'YONETICI'
            ) {
                data =
                    await getAllWorkspaces()

            } else {

                data =
                    await getUserWorkspaces(
                        user.id
                    )
            }

            const list =
                Array.isArray(data)
                    ? data
                    : []

            setWorkspaces(list)

            const savedId =
                Number(
                    localStorage.getItem(
                        'selectedWorkspaceId'
                    )
                )

            const savedExists =
                list.some(
                    workspace =>
                        workspace.id === savedId
                )

            if (savedExists) {

                setSelectedWorkspaceIdState(
                    savedId
                )

            } else if (
                list.length > 0
            ) {

                const firstId =
                    list[0].id

                setSelectedWorkspaceIdState(
                    firstId
                )

                localStorage.setItem(
                    'selectedWorkspaceId',
                    firstId.toString()
                )

            } else {

                setSelectedWorkspaceIdState(
                    null
                )

                localStorage.removeItem(
                    'selectedWorkspaceId'
                )
            }

        } catch (err) {

            setError(
                err.message ||
                'Workspace listesi alınamadı.'
            )

        } finally {

            setLoading(false)
        }
    }


    useEffect(() => {

        if (isAuthenticated) {
            refreshWorkspaces()

        } else {

            setWorkspaces([])

            setSelectedWorkspaceIdState(
                null
            )
        }

    }, [
        isAuthenticated,
        user?.id,
        user?.role
    ])


    function selectWorkspace(
        workspaceId
    ) {
        const numericId =
            Number(workspaceId)

        setSelectedWorkspaceIdState(
            numericId
        )

        localStorage.setItem(
            'selectedWorkspaceId',
            numericId.toString()
        )
    }


    const selectedWorkspace =
        useMemo(
            () =>
                workspaces.find(
                    workspace =>
                        workspace.id ===
                        selectedWorkspaceId
                ) || null,
            [
                workspaces,
                selectedWorkspaceId
            ]
        )


    const value = {
        workspaces,
        selectedWorkspace,
        selectedWorkspaceId,
        loading,
        error,
        selectWorkspace,
        refreshWorkspaces
    }


    return (
        <WorkspaceContext.Provider
            value={value}
        >
            {children}
        </WorkspaceContext.Provider>
    )
}


export function useWorkspace() {

    const context =
        useContext(
            WorkspaceContext
        )

    if (!context) {

        throw new Error(
            'useWorkspace, WorkspaceProvider içerisinde kullanılmalıdır.'
        )
    }

    return context
}