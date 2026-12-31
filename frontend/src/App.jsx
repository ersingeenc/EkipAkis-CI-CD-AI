import {
    Navigate,
    Route,
    Routes
} from 'react-router'

import ProtectedRoute
    from './components/ProtectedRoute'

import AppLayout
    from './layouts/AppLayout'

import LoginPage
    from './pages/LoginPage'

import RegisterPage
    from './pages/RegisterPage'

import DashboardPage
    from './pages/DashboardPage'

import WorkspacePage
    from './pages/WorkspacePage'

import TasksPage
    from './pages/TasksPage'

import DailyStatusPage
    from './pages/DailyStatusPage'

import BlockersPage
    from './pages/BlockersPage'

import NotFoundPage
    from './pages/NotFoundPage'


function App() {
    return (
        <Routes>

            <Route
                path="/"
                element={
                    <Navigate
                        to="/app"
                        replace
                    />
                }
            />


            <Route
                path="/login"
                element={
                    <LoginPage />
                }
            />


            <Route
                path="/register"
                element={
                    <RegisterPage />
                }
            />


            <Route
                path="/app"
                element={
                    <ProtectedRoute>

                        <AppLayout />

                    </ProtectedRoute>
                }
            >

                <Route
                    index
                    element={
                        <DashboardPage />
                    }
                />


                <Route
                    path="workspaces"
                    element={
                        <WorkspacePage />
                    }
                />


                <Route
                    path="tasks"
                    element={
                        <TasksPage />
                    }
                />


                <Route
                    path="statuses"
                    element={
                        <DailyStatusPage />
                    }
                />


                <Route
                    path="blockers"
                    element={
                        <BlockersPage />
                    }
                />

            </Route>


            <Route
                path="*"
                element={
                    <NotFoundPage />
                }
            />

        </Routes>
    )
}

export default App