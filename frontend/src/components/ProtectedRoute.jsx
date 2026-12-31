import {
    Navigate
} from 'react-router'

import {
    useAuth
} from '../context/AuthContext'

function ProtectedRoute({
                            children
                        }) {
    const {
        isAuthenticated,
        loading
    } = useAuth()

    if (loading) {
        return (
            <div className="page-loader">
                <div className="loader" />

                <p>
                    EkipAkış yükleniyor...
                </p>
            </div>
        )
    }

    if (!isAuthenticated) {
        return (
            <Navigate
                to="/login"
                replace
            />
        )
    }

    return children
}

export default ProtectedRoute