import React from 'react'

import ReactDOM
    from 'react-dom/client'

import {
    BrowserRouter
} from 'react-router'

import App
    from './App'

import {
    AuthProvider
} from './context/AuthContext'

import {
    WorkspaceProvider
} from './context/WorkspaceContext'

import './styles/global.css'

import './styles/app-pages.css'


ReactDOM
    .createRoot(
        document.getElementById(
            'root'
        )
    )
    .render(

        <React.StrictMode>

            <BrowserRouter>

                <AuthProvider>

                    <WorkspaceProvider>

                        <App />

                    </WorkspaceProvider>

                </AuthProvider>

            </BrowserRouter>

        </React.StrictMode>
    )