import axios from 'axios'

const http = axios.create({timeout: 300000})

export function getDatabaseConfig() {
    return http.get('/database/config')
}

export function connectDatabase(data) {
    return http.post('/dataSource/connection', data)
}

export function getDatabases() {
    return http.get('/document/getDatabases')
}

export function getTables(params) {
    return http.get('/document/getTables', {params})
}

export function getTableColumnInfo() {
    return http.get('/document/getTableColumnInfo')
}

export function getDataSourceInfo() {
    return http.get('/dataSource/info')
}

export default http
