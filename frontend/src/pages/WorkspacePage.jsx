import {
    useEffect,
    useState
} from 'react'

import {
    Plus,
    Users,
    Settings2
} from 'lucide-react'

import PageHeader
    from '../components/PageHeader'

import Panel
    from '../components/Panel'

import {
    useAuth
} from '../context/AuthContext'

import {
    useWorkspace
} from '../context/WorkspaceContext'

import {
    addWorkspaceMember,
    createWorkspace,
    getWorkspaceMembers,
    removeWorkspaceMember,
    updateWorkspace,
    updateWorkspaceMemberRole
} from '../services/api'


function WorkspacePage() {

    const {
        user
    } = useAuth()

    const {
        workspaces,
        selectedWorkspace,
        selectWorkspace,
        refreshWorkspaces
    } = useWorkspace()

    const [
        members,
        setMembers
    ] = useState([])

    const [
        createOpen,
        setCreateOpen
    ] = useState(false)

    const [
        message,
        setMessage
    ] = useState('')

    const [
        error,
        setError
    ] = useState('')


    const [
        createForm,
        setCreateForm
    ] = useState({
        name: '',
        description: ''
    })


    const [
        editForm,
        setEditForm
    ] = useState({
        name: '',
        description: ''
    })


    const [
        memberForm,
        setMemberForm
    ] = useState({
        userId: '',
        role: 'UYE'
    })


    const canManage =
        user?.role === 'YONETICI' ||
        user?.role === 'TAKIM_LIDERI'


    useEffect(() => {

        if (selectedWorkspace) {

            loadMembers()

            setEditForm({
                name:
                    selectedWorkspace.name ||
                    '',

                description:
                    selectedWorkspace.description ||
                    ''
            })

        } else {

            setMembers([])
        }

    }, [
        selectedWorkspace?.id
    ])


    async function loadMembers() {

        try {

            const data =
                await getWorkspaceMembers(
                    selectedWorkspace.id
                )

            setMembers(
                data || []
            )

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleCreate(
        event
    ) {

        event.preventDefault()

        try {

            const created =
                await createWorkspace({
                    name:
                    createForm.name,

                    description:
                    createForm.description,

                    ownerId:
                    user.id
                })

            setCreateForm({
                name: '',
                description: ''
            })

            await refreshWorkspaces()

            selectWorkspace(
                created.id
            )

            setCreateOpen(false)

            setMessage(
                'Workspace oluşturuldu.'
            )

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleUpdate(
        event
    ) {

        event.preventDefault()

        try {

            await updateWorkspace(
                selectedWorkspace.id,
                {
                    name:
                    editForm.name,

                    description:
                    editForm.description,

                    ownerId:
                    selectedWorkspace.ownerId
                }
            )

            await refreshWorkspaces()

            setMessage(
                'Workspace güncellendi.'
            )

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleAddMember(
        event
    ) {

        event.preventDefault()

        try {

            await addWorkspaceMember(
                selectedWorkspace.id,
                {
                    userId:
                        Number(
                            memberForm.userId
                        ),

                    role:
                    memberForm.role
                }
            )

            setMemberForm({
                userId: '',
                role: 'UYE'
            })

            await loadMembers()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleRoleChange(
        member,
        role
    ) {

        try {

            await updateWorkspaceMemberRole(
                selectedWorkspace.id,
                member.userId,
                role
            )

            await loadMembers()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleRemove(
        member
    ) {

        if (
            !window.confirm(
                'Üye workspace üzerinden çıkarılsın mı?'
            )
        ) {
            return
        }

        try {

            await removeWorkspaceMember(
                selectedWorkspace.id,
                member.userId
            )

            await loadMembers()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    return (
        <div>

            <PageHeader
                kicker="EKİP YÖNETİMİ"
                title="Workspace"
                description="Ekip alanlarını, üyeleri ve çalışma düzenini yönet."
                actions={
                    canManage &&
                    (
                        <button
                            className="button button-primary"
                            onClick={
                                () =>
                                    setCreateOpen(
                                        !createOpen
                                    )
                            }
                        >
                            <Plus size={16} />

                            Workspace oluştur
                        </button>
                    )
                }
            />


            {
                message &&
                (
                    <div className="alert alert-success">
                        {message}
                    </div>
                )
            }


            {
                error &&
                (
                    <div className="alert alert-danger">
                        {error}
                    </div>
                )
            }


            {
                createOpen &&
                (
                    <Panel
                        title="Yeni workspace"
                        className="section-space"
                    >

                        <form
                            className="form-grid"
                            onSubmit={
                                handleCreate
                            }
                        >

                            <Field label="Workspace adı">

                                <input
                                    value={
                                        createForm.name
                                    }
                                    onChange={
                                        event =>
                                            setCreateForm({
                                                ...createForm,
                                                name:
                                                event.target.value
                                            })
                                    }
                                    required
                                />

                            </Field>


                            <Field
                                label="Açıklama"
                                wide
                            >

                <textarea
                    value={
                        createForm.description
                    }
                    onChange={
                        event =>
                            setCreateForm({
                                ...createForm,
                                description:
                                event.target.value
                            })
                    }
                />

                            </Field>


                            <div className="form-actions wide">

                                <button
                                    className="button button-primary"
                                >
                                    Oluştur
                                </button>

                            </div>

                        </form>

                    </Panel>
                )
            }


            <div className="workspace-screen">

                <aside className="workspace-master">

                    <div className="workspace-master-header">
                        Workspace'ler
                    </div>

                    {
                        workspaces.map(
                            workspace => (
                                <button
                                    key={
                                        workspace.id
                                    }
                                    className={
                                        selectedWorkspace?.id ===
                                        workspace.id
                                            ? 'workspace-master-row active'
                                            : 'workspace-master-row'
                                    }
                                    onClick={
                                        () =>
                                            selectWorkspace(
                                                workspace.id
                                            )
                                    }
                                >

                                    <div className="workspace-master-icon">
                                        {
                                            workspace.name
                                                ?.charAt(0)
                                                .toUpperCase()
                                        }
                                    </div>

                                    <div>

                                        <strong>
                                            {workspace.name}
                                        </strong>

                                        <span>
                      Workspace #
                                            {
                                                workspace.id
                                            }
                    </span>

                                    </div>

                                </button>
                            )
                        )
                    }

                </aside>


                <div className="workspace-detail">

                    {
                        !selectedWorkspace
                            ? (
                                <div className="panel-empty">
                                    Workspace seç.
                                </div>
                            )
                            : (
                                <>
                                    <Panel
                                        title={
                                            selectedWorkspace.name
                                        }
                                        description={
                                            selectedWorkspace.description ||
                                            'Workspace açıklaması bulunmuyor.'
                                        }
                                        actions={
                                            <span className="badge neutral">
                        ID #
                                                {
                                                    selectedWorkspace.id
                                                }
                      </span>
                                        }
                                    >

                                        <div className="workspace-info-grid">

                                            <div>

                        <span>
                          Üye sayısı
                        </span>

                                                <strong>
                                                    {
                                                        members.length
                                                    }
                                                </strong>

                                            </div>

                                            <div>

                        <span>
                          Sahip
                        </span>

                                                <strong>
                                                    #
                                                    {
                                                        selectedWorkspace.ownerId
                                                    }
                                                </strong>

                                            </div>

                                        </div>

                                    </Panel>


                                    <Panel
                                        title="Ekip üyeleri"
                                        description="Workspace içindeki kullanıcılar ve yetkileri."
                                        className="section-space"
                                        actions={
                                            <Users size={17} />
                                        }
                                    >

                                        <div className="members-table">

                                            <div className="members-head">

                        <span>
                          Kullanıcı
                        </span>

                                                <span>
                          Rol
                        </span>

                                                <span />

                                            </div>


                                            {
                                                members.map(
                                                    member => (
                                                        <div
                                                            className="members-row"
                                                            key={
                                                                member.id
                                                            }
                                                        >

                                                            <div className="member-person">

                                <span className="member-avatar">
                                  {
                                      member.userId
                                  }
                                </span>

                                                                <div>

                                                                    <strong>
                                                                        Kullanıcı #
                                                                        {
                                                                            member.userId
                                                                        }
                                                                    </strong>

                                                                    <small>
                                                                        ID:
                                                                        {' '}
                                                                        {
                                                                            member.userId
                                                                        }
                                                                    </small>

                                                                </div>

                                                            </div>


                                                            {
                                                                canManage &&
                                                                member.role !==
                                                                'SAHIP'
                                                                    ? (
                                                                        <select
                                                                            value={
                                                                                member.role
                                                                            }
                                                                            onChange={
                                                                                event =>
                                                                                    handleRoleChange(
                                                                                        member,
                                                                                        event.target.value
                                                                                    )
                                                                            }
                                                                        >

                                                                            <option value="UYE">
                                                                                Üye
                                                                            </option>

                                                                            <option value="TAKIM_LIDERI">
                                                                                Takım Lideri
                                                                            </option>

                                                                        </select>
                                                                    )
                                                                    : (
                                                                        <span className="badge neutral">
                                      {
                                          member.role
                                      }
                                    </span>
                                                                    )
                                                            }


                                                            {
                                                                canManage &&
                                                                member.role !==
                                                                'SAHIP' &&
                                                                (
                                                                    <button
                                                                        className="text-danger"
                                                                        onClick={
                                                                            () =>
                                                                                handleRemove(
                                                                                    member
                                                                                )
                                                                        }
                                                                    >
                                                                        Çıkar
                                                                    </button>
                                                                )
                                                            }

                                                        </div>
                                                    )
                                                )
                                            }

                                        </div>


                                        {
                                            canManage &&
                                            (
                                                <form
                                                    className="member-add-bar"
                                                    onSubmit={
                                                        handleAddMember
                                                    }
                                                >

                                                    <input
                                                        type="number"
                                                        placeholder="Kullanıcı ID"
                                                        value={
                                                            memberForm.userId
                                                        }
                                                        onChange={
                                                            event =>
                                                                setMemberForm({
                                                                    ...memberForm,
                                                                    userId:
                                                                    event.target.value
                                                                })
                                                        }
                                                        required
                                                    />

                                                    <select
                                                        value={
                                                            memberForm.role
                                                        }
                                                        onChange={
                                                            event =>
                                                                setMemberForm({
                                                                    ...memberForm,
                                                                    role:
                                                                    event.target.value
                                                                })
                                                        }
                                                    >

                                                        <option value="UYE">
                                                            Üye
                                                        </option>

                                                        <option value="TAKIM_LIDERI">
                                                            Takım Lideri
                                                        </option>

                                                    </select>

                                                    <button
                                                        className="button button-secondary"
                                                    >
                                                        Üye ekle
                                                    </button>

                                                </form>
                                            )
                                        }

                                    </Panel>


                                    {
                                        canManage &&
                                        (
                                            <Panel
                                                title="Workspace ayarları"
                                                description="İsim ve açıklamayı düzenle."
                                                className="section-space"
                                                actions={
                                                    <Settings2 size={17} />
                                                }
                                            >

                                                <form
                                                    className="form-grid"
                                                    onSubmit={
                                                        handleUpdate
                                                    }
                                                >

                                                    <Field label="Workspace adı">

                                                        <input
                                                            value={
                                                                editForm.name
                                                            }
                                                            onChange={
                                                                event =>
                                                                    setEditForm({
                                                                        ...editForm,
                                                                        name:
                                                                        event.target.value
                                                                    })
                                                            }
                                                        />

                                                    </Field>


                                                    <Field
                                                        label="Açıklama"
                                                        wide
                                                    >

                            <textarea
                                value={
                                    editForm.description
                                }
                                onChange={
                                    event =>
                                        setEditForm({
                                            ...editForm,
                                            description:
                                            event.target.value
                                        })
                                }
                            />

                                                    </Field>


                                                    <div className="form-actions wide">

                                                        <button
                                                            className="button button-primary"
                                                        >
                                                            Değişiklikleri kaydet
                                                        </button>

                                                    </div>

                                                </form>

                                            </Panel>
                                        )
                                    }

                                </>
                            )
                    }

                </div>

            </div>

        </div>
    )
}


function Field({
                   label,
                   wide,
                   children
               }) {

    return (
        <label
            className={
                wide
                    ? 'form-field wide'
                    : 'form-field'
            }
        >

      <span>
        {label}
      </span>

            {children}

        </label>
    )
}


export default WorkspacePage