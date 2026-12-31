import {
    createContext,
    useContext,
    useEffect,
    useState
} from 'react'

import {
    loginRequest,
    registerRequest
} from '../services/api'

const AuthContext =
    createContext(null)


export function AuthProvider({
                                 children
                             }) {
    const [user, setUser] =
        useState(null)

    const [loading, setLoading] =
        useState(true)

    useEffect(() => {

        const storedUser =
            localStorage.getItem(
                'user'
            )

        const token =
            localStorage.getItem(
                'token'
            )

        if (
            storedUser &&
            token
        ) {
            try {

                setUser(
                    JSON.parse(storedUser)
                )

            } catch {

                localStorage.removeItem(
                    'user'
                )

                localStorage.removeItem(
                    'token'
                )
            }
        }

        setLoading(false)

    }, [])


    async function login(
        email,
        password
    ) {
        const response =
            await loginRequest(
                email,
                password
            )

        const loggedUser = {
            id: response.userId,
            name: response.name,
            email: response.email,
            role: response.role
        }

        localStorage.setItem(
            'token',
            response.token
        )

        localStorage.setItem(
            'user',
            JSON.stringify(
                loggedUser
            )
        )

        setUser(
            loggedUser
        )

        return loggedUser
    }


    async function register(
        name,
        email,
        password
    ) {
        return registerRequest(
            name,
            email,
            password
        )
    }


    function logout() {

        localStorage.removeItem(
            'token'
        )

        localStorage.removeItem(
            'user'
        )

        localStorage.removeItem(
            'selectedWorkspaceId'
        )

        setUser(null)
    }


    const value = {
        user,
        loading,
        login,
        register,
        logout,
        isAuthenticated: !!user
    }

    return (
        <AuthContext.Provider
            value={value}
        >
            {children}
        </AuthContext.Provider>
    )
}


export function useAuth() {

    const context =
        useContext(
            AuthContext
        )

    if (!context) {
        throw new Error(
            'useAuth, AuthProvider içerisinde kullanılmalıdır.'
        )
    }

    return context
}