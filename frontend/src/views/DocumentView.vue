<template>
    <div class="document-layout">
        <!-- 顶部导航栏 -->
        <header class="topbar unselectable">
            <div class="topbar-brand" title="返回连接页" @click="goBack">
                <span class="brand-logo">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#FFFFFF"
                         stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <ellipse cx="12" cy="5" rx="9" ry="3"></ellipse>
                        <path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"></path>
                        <path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"></path>
                    </svg>
                </span>
                <span class="brand-name">DbSnap</span>
                <span class="brand-divider"></span>
                <span class="brand-sub">数据库文档</span>
            </div>

            <div class="topbar-actions">
                <div class="topbar-search" :class="{focused: searchFocused}">
                    <el-icon class="search-icon" :size="15"><Search/></el-icon>
                    <input v-model="filterText" placeholder="搜索数据库或表"
                           spellcheck="false"
                           @focus="searchFocused = true" @blur="searchFocused = false"/>
                </div>
                <format-select v-model="documentType"/>
                <button class="btn btn-outline" type="button" @click="preview(documentType)">预览文档</button>
                <button class="btn btn-primary" type="button" @click="download(documentType)">
                    <el-icon :size="15"><Download/></el-icon>
                    下载文档
                </button>
            </div>
        </header>

        <div class="workspace">
            <!-- 侧边栏 -->
            <aside class="sidebar" :style="{width: asideWidth + 'px'}">
                <div class="sidebar-header unselectable">
                    <span class="sidebar-title">数据库</span>
                    <span class="sidebar-count" v-if="databases.length">{{ databases.length }}</span>
                    <button class="icon-btn" :class="{spinning: refreshing}" type="button"
                            title="刷新数据库列表" @click="refreshDatabases">
                        <el-icon :size="15"><Refresh/></el-icon>
                    </button>
                </div>

                <div class="sidebar-filter">
                    <el-icon class="search-icon" :size="14"><Search/></el-icon>
                    <input v-model="filterText" placeholder="筛选数据库…" spellcheck="false"/>
                </div>

                <div class="sidebar-selectall unselectable">
                    <span class="checkmark" :class="{checked: selectAll.checked, indeterminate: selectAll.indeterminate}"
                          @click="toggleSelectAll"></span>
                    <span class="selectall-label">全选</span>
                    <span class="selectall-meta">已连接 {{ databases.length }} 个库</span>
                </div>

                <div class="sidebar-tree"
                     v-loading="treeLoading"
                     element-loading-text="正在加载...">
                    <div class="db-item" v-for="db in filteredDatabases" :key="db.nodeId">
                        <div class="db-row" :class="{active: db.checked || db.indeterminate}"
                             :title="db.labelName" @click="toggleExpand(db)">
                            <span class="checkmark"
                                  :class="{checked: db.checked, indeterminate: db.indeterminate}"
                                  @click.stop.prevent="toggleDb(db, !db.checked)"></span>
                            <img class="row-icon" src="/icon/svg/database.svg" alt=""/>
                            <span class="row-name">{{ db.labelName }}</span>
                            <span class="row-count">{{ db.childrenCount }}</span>
                        </div>
                        <template v-if="dbExpanded(db)">
                            <div class="table-row" v-for="table in visibleTables(db)" :key="table.nodeId"
                                 :class="{active: table.checked}"
                                 :title="table.description || table.labelName"
                                 @click="toggleTable(db, table)">
                                <span class="checkmark" :class="{checked: table.checked}"
                                      @click.stop.prevent="toggleTable(db, table)"></span>
                                <img class="row-icon" src="/icon/svg/database-table.svg" alt=""/>
                                <span class="row-name">{{ table.labelName }}</span>
                            </div>
                            <div class="table-empty" v-if="!db.tablesLoading && !(db.tables || []).length">
                                暂无数据表
                            </div>
                        </template>
                    </div>
                    <div class="tree-empty" v-if="!treeLoading && databases.length && !filteredDatabases.length">
                        未找到匹配的数据库
                    </div>
                </div>

                <footer class="sidebar-footer unselectable">
                    <span class="status-dot"></span>
                    <span class="status-text">{{ dataSourceType ? dataSourceType + ' · 已连接' : '未连接数据源' }}</span>
                </footer>
            </aside>

            <div class="drag-bar" title="拖拽调整宽度" @mousedown="startResize"></div>

            <!-- 主内容区 -->
            <main class="main-area">
                <div class="main-toolbar unselectable">
                    <span class="preview-badge">预览</span>
                    <h1 class="doc-title" :title="docTitle">{{ docTitle }}</h1>
                    <span class="doc-meta">{{ docMeta }}</span>
                    <div class="toolbar-right">
                        <div class="seg-tabs">
                            <button type="button" :class="{active: activeTab === 'document'}"
                                    @click="activeTab = 'document'">文档</button>
                            <button type="button" :class="{active: activeTab === 'format'}"
                                    @click="activeTab = 'format'">格式</button>
                        </div>
                        <span class="toolbar-divider"></span>
                        <div class="zoom-control">
                            <button type="button" title="缩小" @click="zoomStep(-10)">
                                <el-icon :size="14"><Minus/></el-icon>
                            </button>
                            <span class="zoom-value">{{ zoom }}%</span>
                            <button type="button" title="放大" @click="zoomStep(10)">
                                <el-icon :size="14"><Plus/></el-icon>
                            </button>
                        </div>
                    </div>
                </div>

                <div class="main-body"
                     v-loading="loading"
                     :element-loading-text="loadingMessage"
                     element-loading-background="rgba(255, 255, 255, 0.6)">
                    <!-- 文档预览 -->
                    <section class="preview-stage" v-show="activeTab === 'document'">
                        <div class="preview-empty" v-if="!hasPreview && !loading">
                            <el-icon :size="44" class="empty-icon"><Document/></el-icon>
                            <p class="empty-title">暂无文档预览</p>
                            <p class="empty-hint">在左侧勾选数据表，点击右上角「预览文档」生成预览</p>
                        </div>
                        <!-- PDF：对 iframe 整体做 transform 缩放 -->
                        <div class="preview-frame transform-zoom" v-show="renderKind === 'pdf'"
                             :style="transformZoomStyle">
                            <iframe :src="previewSrc"></iframe>
                        </div>
                        <!-- HTML / Markdown：同源 blob，可直接对内部文档设置 zoom -->
                        <div class="preview-frame" v-show="renderKind === 'html'" style="height: 100%;">
                            <iframe ref="markupIframeRef" :src="previewSrc" @load="applyIframeZoom"></iframe>
                        </div>
                        <!-- Word：docx 原渲染 -->
                        <div class="word-scroll" v-show="renderKind === 'docx'">
                            <div ref="docxDocSlotRef" :style="{zoom: zoomScale}"></div>
                        </div>
                    </section>

                    <!-- 格式设置 / 表格列编辑 -->
                    <section class="panel-scroll" v-show="activeTab === 'format'">
                        <column-panel :all-columns="allColumns"
                                      :default-columns="defaultColumns"
                                      :placeholder-map="placeholderMap"
                                      @reset="reloadColumns"/>

                        <format-panel :format-style="formatStyle"
                                      @reset="resetFormatStyle"/>
                    </section>
                </div>
            </main>
        </div>
    </div>
</template>

<script setup>
import {computed, nextTick, onBeforeUnmount, onMounted, ref, watch} from 'vue'
import {ElMessage} from 'element-plus'
import {Document, Download, Minus, Plus, Refresh, Search} from '@element-plus/icons-vue'
import {marked} from 'marked'
import {renderAsync} from 'docx-preview'
import http, {getDatabases, getDataSourceInfo, getTableColumnInfo, getTables} from '../api'
import {DOCUMENT_TYPES, DOCUMENT_TYPE_STORAGE_KEY} from '../constants'
import FormatSelect from '../components/FormatSelect.vue'
import FormatPanel from '../components/FormatPanel.vue'
import ColumnPanel from '../components/ColumnPanel.vue'

const DEFAULT_FORMAT_STYLE = {
    database: {format: '数据库名称 ${databaseName}', fontSize: 20, bold: true},
    table: {format: '${tableName} ${description}', fontSize: 14, bold: false},
    fileName: '数据库文档_yyyy-MM-dd'
}
const ASIDE_STORAGE_KEY = 'DbSnap:asideWidth'
const ASIDE_MIN_WIDTH = 240
const ASIDE_MAX_WIDTH = 520
const ZOOM_MIN = 50
const ZOOM_MAX = 150
const ZOOM_STEP = 10
// 各文档类型的格式配置分开存储
const COLUMN_STORAGE_PREFIX = 'DbSnap:columnConfig:'
const FORMAT_STORAGE_PREFIX = 'DbSnap:formatStyle:'
// 旧版共用配置，仅作为首次读取的兜底，避免已有设置丢失
const LEGACY_COLUMN_STORAGE_KEY = 'column-config'
const LEGACY_FORMAT_STORAGE_KEY = 'DbSnap:formatStyle'

const loading = ref(false)
const loadingMessage = ref('')
const activeTab = ref('document')
const storedDocumentType = localStorage.getItem(DOCUMENT_TYPE_STORAGE_KEY)
const documentType = ref(DOCUMENT_TYPES.some(item => item.type === storedDocumentType) ? storedDocumentType : 'word')
const zoom = ref(100)
const filterText = ref('')
const searchFocused = ref(false)

const databases = ref([])
const treeLoading = ref(false)
const refreshing = ref(false)
const dataSourceType = ref('')

const allColumns = ref([])
const defaultColumns = ref([])
const placeholderMap = ref({})

const previewType = ref('')
const previewSrc = ref('')
const hasPreview = ref(false)
const markupIframeRef = ref(null)
const renderKind = ref('')             // docx | html | pdf
const docxDocSlotRef = ref(null)
let docxHostEl = null

const formatStyle = ref(deepCopy(DEFAULT_FORMAT_STYLE))
const asideWidth = ref(Number(localStorage.getItem(ASIDE_STORAGE_KEY)) || 300)

const zoomScale = computed(() => zoom.value / 100)

// transform 缩放配合宽高补偿，保证缩放后仍然铺满预览区
const transformZoomStyle = computed(() => ({
    width: (100 / zoomScale.value) + '%',
    height: (100 / zoomScale.value) + '%',
    transform: `scale(${zoomScale.value})`,
    transformOrigin: '0 0'
}))

const selectAll = computed(() => {
    const total = databases.value.length
    if (!total) {
        return {checked: false, indeterminate: false}
    }
    const full = databases.value.filter(db => db.checked).length
    const part = databases.value.filter(db => db.indeterminate).length
    return {checked: full === total, indeterminate: (full + part) > 0 && full < total}
})

const keyword = computed(() => filterText.value.trim().toLowerCase())

const filteredDatabases = computed(() => {
    if (!keyword.value) {
        return databases.value
    }
    return databases.value.filter(db => dbMatches(db) || matchedTables(db).length > 0)
})

function dbMatches(db) {
    return !keyword.value || db.labelName.toLowerCase().includes(keyword.value)
}

function matchedTables(db) {
    if (!keyword.value || !db.tablesLoaded) {
        return []
    }
    return (db.tables || []).filter(table => table.labelName.toLowerCase().includes(keyword.value))
}

// 搜索时强制展开以便展示匹配表；正常状态按点击展开
function dbExpanded(db) {
    return keyword.value ? dbMatches(db) || matchedTables(db).length > 0 : db.expanded
}

function visibleTables(db) {
    if (keyword.value) {
        return dbMatches(db) ? (db.tables || []) : matchedTables(db)
    }
    return db.expanded ? (db.tables || []) : []
}

const selectedTableCount = computed(() => {
    return databases.value.reduce((sum, db) => {
        if (db.checked && !db.tablesLoaded) {
            return sum + (db.childrenCount || 0)
        }
        return sum + (db.tables || []).filter(table => table.checked).length
    }, 0)
})

const selectedDatabaseCount = computed(() => {
    return databases.value.filter(db => db.checked || db.indeterminate).length
})

const docTitle = computed(() => {
    if (!selectedDatabaseCount.value) {
        return '数据库文档'
    }
    if (selectedDatabaseCount.value === 1) {
        const db = databases.value.find(item => item.checked || item.indeterminate)
        const formatted = (formatStyle.value.database.format || '').replace('${databaseName}', db.labelName).trim()
        return formatted || '数据库文档'
    }
    return `数据库文档（${selectedDatabaseCount.value} 个库）`
})

const docMeta = computed(() => {
    if (activeTab.value !== 'format') {
        const type = previewType.value || documentType.value
        const name = (DOCUMENT_TYPES.find(item => item.type === type) || {}).name || ''
        return selectedTableCount.value ? `${name} · ${selectedTableCount.value} 张表` : name
    }
    return `${allColumns.value.length} 列 · ${defaultColumns.value.length} 列已启用`
})

watch(zoomScale, () => {
    nextTick(applyIframeZoom)
    if (docxHostEl) {
        docxHostEl.style.zoom = String(zoomScale.value)
    }
})

function deepCopy(value) {
    return JSON.parse(JSON.stringify(value))
}

function showMessage(type, message) {
    ElMessage({message, type})
}

// ==================== 侧边栏数据 ====================

async function loadDatabases() {
    treeLoading.value = true
    try {
        const list = await fetchDatabases()
        databases.value = list.map(db => ({
            ...db,
            tables: null,
            tablesLoaded: false,
            tablesLoading: false,
            expanded: false,
            checked: false,
            indeterminate: false
        }))
    } catch (err) {
        showMessage('error', err.message)
    } finally {
        treeLoading.value = false
    }
}

async function refreshDatabases() {
    refreshing.value = true
    await loadDatabases()
    refreshing.value = false
}

function fetchDatabases() {
    return new Promise((resolve, reject) => {
        getDatabases().then(res => {
            if (res.data.code === 200) {
                resolve(res.data.data)
            } else {
                reject(new Error('数据加载失败'))
            }
        }).catch(reject)
    })
}

function fetchTables(db) {
    return new Promise((resolve, reject) => {
        getTables({parentNodeId: db.nodeId, schemaName: db.labelName}).then(res => {
            if (res.data.code === 200) {
                resolve(res.data.data)
            } else {
                reject(new Error('数据加载失败'))
            }
        }).catch(reject)
    })
}

async function ensureTables(db) {
    if (db.tablesLoaded || db.childrenCount === 0) {
        db.tablesLoaded = true
        return
    }
    db.tablesLoading = true
    try {
        const tables = await fetchTables(db)
        // 已勾选的库，新加载的表默认全部勾选
        db.tables = tables.map(table => ({...table, checked: db.checked}))
        db.tablesLoaded = true
    } catch (err) {
        showMessage('error', err.message)
    } finally {
        db.tablesLoading = false
    }
}

function toggleExpand(db) {
    db.expanded = !db.expanded
    if (db.expanded) {
        ensureTables(db)
    }
}

async function toggleDb(db, checked) {
    db.checked = checked
    db.indeterminate = false
    if (checked) {
        await ensureTables(db)
    }
    ;(db.tables || []).forEach(table => {
        table.checked = checked
    })
}

function toggleTable(db, table) {
    table.checked = !table.checked
    syncDbState(db)
}

function syncDbState(db) {
    const tables = db.tables || []
    if (!tables.length) {
        return
    }
    const checkedCount = tables.filter(table => table.checked).length
    db.checked = checkedCount === tables.length
    db.indeterminate = checkedCount > 0 && checkedCount < tables.length
}

async function toggleSelectAll() {
    const target = !selectAll.value.checked
    treeLoading.value = true
    try {
        // 全选需要逐库加载表结构，并发执行
        await Promise.all(databases.value.map(db => toggleDb(db, target)))
    } finally {
        treeLoading.value = false
    }
}

function startResize(event) {
    const startX = event.clientX
    const startWidth = asideWidth.value
    const iframe = document.querySelector('iframe')
    // 拖拽期间禁用 iframe 交互，避免鼠标事件被吞
    if (iframe) {
        iframe.style.pointerEvents = 'none'
    }
    const onMove = moveEvent => {
        asideWidth.value = Math.min(ASIDE_MAX_WIDTH, Math.max(ASIDE_MIN_WIDTH, startWidth + moveEvent.clientX - startX))
    }
    const onUp = () => {
        document.removeEventListener('mousemove', onMove)
        document.removeEventListener('mouseup', onUp)
        if (iframe) {
            iframe.style.pointerEvents = 'auto'
        }
        localStorage.setItem(ASIDE_STORAGE_KEY, String(asideWidth.value))
    }
    document.addEventListener('mousemove', onMove)
    document.addEventListener('mouseup', onUp)
    event.preventDefault()
}

// ==================== 列配置 ====================

function columnStorageKey() {
    return COLUMN_STORAGE_PREFIX + documentType.value
}

function formatStorageKey() {
    return FORMAT_STORAGE_PREFIX + documentType.value
}

function loadColumnConfig() {
    const configStr = localStorage.getItem(columnStorageKey()) || localStorage.getItem(LEGACY_COLUMN_STORAGE_KEY)
    if (configStr) {
        try {
            const config = JSON.parse(configStr)
            allColumns.value = config.allColumns
            defaultColumns.value = config.defaultColumns
            placeholderMap.value = buildPlaceholderMap(allColumns.value)
            return
        } catch (e) {
            // 配置损坏时回退到后端加载
        }
    }
    getTableColumns()
}

function getTableColumns() {
    getTableColumnInfo().then(res => {
        if (res.data.code === 200) {
            allColumns.value = res.data.data.allColumns
            defaultColumns.value = res.data.data.defaultColumns
            placeholderMap.value = buildPlaceholderMap(allColumns.value)
            saveColumnConfig()
        } else {
            showMessage('error', '数据加载失败')
        }
    }).catch(err => {
        showMessage('error', err.message)
    })
}

function saveColumnConfig() {
    localStorage.setItem(columnStorageKey(), JSON.stringify({
        allColumns: allColumns.value,
        defaultColumns: defaultColumns.value
    }))
}

// 列配置即时生效：编辑/勾选/拖拽后自动持久化
watch([allColumns, defaultColumns], () => saveColumnConfig(), {deep: true})

function buildPlaceholderMap(columns) {
    const map = {}
    columns.forEach(item => {
        map[item.value] = item.label
    })
    return map
}

function reloadColumns() {
    getTableColumns()
}// ==================== 文档格式 ====================

function initFormatStyle() {
    let saved = null
    try {
        const raw = localStorage.getItem(formatStorageKey()) || localStorage.getItem(LEGACY_FORMAT_STORAGE_KEY)
        saved = raw ? JSON.parse(raw) : null
    } catch (e) {
        saved = null
    }
    formatStyle.value = mergeFormatStyle(saved)
}

function mergeFormatStyle(saved) {
    const base = deepCopy(DEFAULT_FORMAT_STYLE)
    if (!saved) {
        return base
    }
    return {
        database: {...base.database, ...(saved.database || {})},
        table: {...base.table, ...(saved.table || {})},
        fileName: saved.fileName == null ? base.fileName : saved.fileName
    }
}

// 格式配置即时生效：编辑后自动持久化
watch(formatStyle, () => {
    localStorage.setItem(formatStorageKey(), JSON.stringify(formatStyle.value))
}, {deep: true})

function resetFormatStyle() {
    formatStyle.value = deepCopy(DEFAULT_FORMAT_STYLE)
    showMessage('success', '已恢复默认格式')
}

// 切换文档类型时，加载该类型独立的列配置与格式配置
watch(documentType, () => {
    loadColumnConfig()
    initFormatStyle()
})

// ==================== 预览 / 下载 ====================

function getCheckedNodes() {
    const nodes = []
    for (const db of databases.value) {
        const checkedTables = (db.tables || []).filter(table => table.checked)
        if (db.checked || checkedTables.length) {
            nodes.push({
                schemaNode: true,
                nodeId: db.nodeId,
                parentNodeId: null,
                labelName: db.labelName,
                description: db.description,
                childrenCount: db.childrenCount
            })
            for (const table of checkedTables) {
                nodes.push({
                    schemaNode: false,
                    nodeId: table.nodeId,
                    parentNodeId: table.parentNodeId,
                    labelName: table.labelName,
                    description: table.description
                })
            }
        }
    }
    return nodes
}

function buildRequestBody() {
    return {
        dataList: getCheckedNodes(),
        defaultColumns: allColumns.value.filter(item => defaultColumns.value.includes(item.value)),
        formatStyle: formatStyle.value
    }
}

async function preview(type) {
    if (getCheckedNodes().length === 0) {
        showMessage('error', '当前未选中任何数据表')
        return
    }
    loadingMessage.value = '正在拼命加载中...'
    loading.value = true
    previewType.value = type
    activeTab.value = 'document'
    try {
        const res = await http({
            method: 'post',
            url: `/document/${type}/preview`,
            // markdown 返回文本，其余格式返回二进制流
            responseType: type === 'markdown' ? 'text' : 'arraybuffer',
            data: buildRequestBody()
        })
        if (res.status !== 200) {
            showMessage('error', '预览失败')
            return
        }
        if (type === 'word') {
            renderKind.value = 'docx'
            await mountDocxPreview(res.data)
        } else if (type === 'markdown') {
            renderKind.value = 'html'
            renderMarkdownPreview(String(res.data))
        } else if (type === 'html') {
            const source = new TextDecoder('utf-8').decode(res.data)
            renderKind.value = 'html'
            updatePreviewSrc(new Blob([source], {type: 'text/html;charset=utf-8'}))
        } else {
            renderKind.value = 'pdf'
            updatePreviewSrc(new Blob([res.data], {type: 'application/pdf'}))
        }
        hasPreview.value = true
        await nextTick(applyIframeZoom)
    } catch (err) {
        showMessage('error', err.message)
    } finally {
        loading.value = false
    }
}

function updatePreviewSrc(blob) {
    revokePreviewSrc()
    previewSrc.value = URL.createObjectURL(blob)
}

function revokePreviewSrc() {
    if (previewSrc.value) {
        URL.revokeObjectURL(previewSrc.value)
        previewSrc.value = ''
    }
}

// blob 地址与页面同源，可直接对内部文档设置缩放
function applyIframeZoom() {
    const frame = markupIframeRef.value
    if (!frame) {
        return
    }
    try {
        const doc = frame.contentDocument
        if (doc && doc.documentElement) {
            doc.documentElement.style.zoom = String(zoomScale.value)
        }
    } catch (e) {
        // 非同源文档无法注入缩放样式，忽略
    }
}

function renderMarkdownPreview(markdown) {
    const html = marked.parse(markdown)
    const page = `<!doctype html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <style>
        html {
            font-size: 16px;
        }
        body {
            font-family: "Open Sans", "Clear Sans", "Helvetica Neue", Helvetica, "PingFang SC", "Microsoft YaHei", Arial, sans-serif;
            color: #333;
            line-height: 1.6;
            max-width: 860px;
            margin: 0 auto;
            padding: 30px;
        }
        h1, h2, h3, h4, h5, h6 {
            margin: 1rem 0;
            font-weight: bold;
            line-height: 1.4;
        }
        h1 {
            font-size: 2.25em;
            padding-bottom: .3em;
            border-bottom: 1px solid #eee;
        }
        h2 {
            font-size: 1.75em;
            padding-bottom: .3em;
            border-bottom: 1px solid #eee;
        }
        h3 { font-size: 1.5em; }
        h4 { font-size: 1.25em; }
        h5 { font-size: 1em; }
        h6 { font-size: 1em; color: #777; }
        h1:first-child { margin-top: 0; }
        p, blockquote, ul, ol, dl, table, pre {
            margin: 0 0 1rem 0;
        }
        blockquote {
            border-left: 4px solid #dfe2e5;
            padding: 0 15px;
            color: #777;
        }
        table {
            border-collapse: collapse;
            width: 100%;
            padding: 0;
            word-break: initial;
        }
        table tr { border-top: 1px solid #dfe2e5; }
        table tr:nth-child(2n), thead { background-color: #f8f8f8; }
        table tr th {
            font-weight: bold;
            border: 1px solid #dfe2e5;
            border-bottom: 0;
            padding: 6px 13px;
        }
        table tr td {
            border: 1px solid #dfe2e5;
            padding: 6px 13px;
        }
        code, tt {
            padding: 2px 4px;
            background-color: #f8f8f8;
            border-radius: 3px;
            font-family: "SFMono-Regular", Consolas, "Liberation Mono", Menlo, Courier, monospace;
            font-size: .9em;
        }
        pre {
            background: #f8f8f8;
            padding: 16px;
            overflow: auto;
        }
        pre code {
            background: none;
            padding: 0;
        }
        a { color: #4183C4; text-decoration: none; }
        hr {
            height: 2px;
            background-color: #e7e7e7;
            border: 0;
            margin: 16px 0;
        }
        img { max-width: 100%; }
    </style>
</head>
<body>${html}</body>
</html>`
    updatePreviewSrc(new Blob([page], {type: 'text/html;charset=utf-8'}))
}

// ==================== Word 预览（docx-preview） ====================

function ensureDocxHost() {
    if (!docxHostEl) {
        docxHostEl = document.createElement('div')
        docxHostEl.className = 'docx-host'
        docxHostEl.style.zoom = String(zoomScale.value)
    }
    return docxHostEl
}

async function mountDocxPreview(buffer) {
    const host = ensureDocxHost()
    host.innerHTML = ''
    // 样式元素注入 host 内部，避免污染外层文档
    await renderAsync(buffer, host, host)
    await nextTick()
    const slot = docxDocSlotRef.value
    if (slot && host.parentElement !== slot) {
        slot.appendChild(host)
    }
}

function download(type) {
    if (getCheckedNodes().length === 0) {
        showMessage('error', '当前未选中任何数据表')
        return
    }
    loadingMessage.value = '正在下载中...'
    loading.value = true
    http({
        method: 'post',
        url: `/document/${type}/download`,
        responseType: 'blob',
        data: buildRequestBody()
    }).then(res => {
        if (res.status === 200) {
            const blob = new Blob([res.data])
            const url = window.URL.createObjectURL(blob)
            const downloadElement = document.createElement('a')
            downloadElement.style.display = 'none'
            downloadElement.href = url
            downloadElement.setAttribute('download', decodeURIComponent(res.headers['filename']))
            document.body.appendChild(downloadElement)
            downloadElement.click()
            document.body.removeChild(downloadElement)
            window.URL.revokeObjectURL(url)
            showMessage('success', '下载成功')
        } else {
            showMessage('error', '下载失败')
        }
        loading.value = false
    }).catch(err => {
        showMessage('error', err.message)
        loading.value = false
    })
}

// ==================== 缩放 ====================

function zoomStep(delta) {
    zoom.value = Math.min(ZOOM_MAX, Math.max(ZOOM_MIN, zoom.value + delta))
}

// ==================== 其他 ====================

function goBack() {
    // 整页跳转回首页，触发后端清除数据源连接
    window.location.href = '/'
}

onMounted(() => {
    loadColumnConfig()
    initFormatStyle()
    loadDatabases()
    getDataSourceInfo().then(res => {
        if (res.data.code === 200) {
            dataSourceType.value = res.data.data.type || ''
        }
    }).catch(() => {
    })
})

onBeforeUnmount(() => {
    revokePreviewSrc()
})
</script>
