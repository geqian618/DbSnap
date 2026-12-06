<template>
    <div class="connect-page">
        <div class="container">
            <div class="action-items">
                <el-tooltip class="item" effect="dark" content="前往Gitee" placement="bottom">
                    <a href="https://gitee.com/geqian618/DbSnap" target="_blank">
                        <img src="/icon/svg/gitee.svg" width="35" alt="gitee"/>
                    </a>
                </el-tooltip>
                <el-tooltip class="item" effect="dark" content="前往Github" placement="bottom">
                    <a href="https://github.com/geqian618/DBSnap" target="_blank">
                        <img src="/icon/svg/github.svg" width="35" alt="github"/>
                    </a>
                </el-tooltip>

                <el-popover placement="bottom-end" width="470" trigger="hover" popper-class="admire-popover">
                    <div class="admire-images">
                        <div class="admire-item">
                            <img class="admire-image" src="/images/赞赏码.jpg" alt="微信赞赏码"/>
                            <span>微信扫一扫</span>
                        </div>
                        <div class="admire-item">
                            <img class="admire-image" src="/images/支付宝赞赏码.png" alt="支付宝赞赏码"/>
                            <span>支付宝扫一扫</span>
                        </div>
                    </div>
                    <template #reference>
                        <img src="/icon/svg/admire.svg" width="35" alt="赞赏"/>
                    </template>
                </el-popover>

            </div>
            <div class="icon-grid">
                <div class="icon-item unselectable"
                     v-for="(database, index) in developedDatabases"
                     :key="index"
                     @click="selectDatabase(database)">
                    <img :src="database.icon" width="100" height="100" alt=""/>
                    <span>{{ database.aliasName || database.type }}</span>
                </div>
            </div>
        </div>

        <el-dialog v-loading="loading"
                   element-loading-text="正在加载中..."
                   element-loading-spinner="el-icon-loading"
                   element-loading-background="rgba(0, 0, 0, 0.8)"
                   width="600px"
                   :lock-scroll="false"
                   title="连接数据库"
                   destroy-on-close
                   @close="handleClose"
                   @closed="handleClosed"
                   v-model="dialogFormVisible">
            <el-form :model="form" :rules="rules" ref="ruleForm">
                <el-form-item v-for="({key, label}, index) in properties"
                              :key="index"
                              :label="label"
                              :label-width="formLabelWidth"
                              :prop="key">
                    <el-input v-model="form[key]"
                              :placeholder="`请输入${label}`"
                              :show-password="key === 'password'">
                    </el-input>
                </el-form-item>
            </el-form>

            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="dialogFormVisible = false">取 消</el-button>
                    <el-button type="primary" @click="submitForm('ruleForm')">确 定</el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script>
import { ElMessage } from 'element-plus'
import { connectDatabase, getDatabaseConfig } from '../api'

export default {
    name: 'ConnectView',
    data() {
        return {
            dialogFormVisible: false,
            formLabelWidth: '120px',
            loading: false,
            databases: [],
            properties: [],
            form: {},
            rules: {},
        }
    },
    computed: {
        developedDatabases() {
            return this.databases.filter(database => database.developed)
        }
    },
    mounted() {
        this.getDatabaseConfig()
        this.handleKeyDown()
    },
    unmounted() {
        document.removeEventListener('keydown', this.onKeyDown)
    },
    methods: {
        handleKeyDown() {
            document.addEventListener('keydown', this.onKeyDown)
        },
        onKeyDown(event) {
            if (event.key === 'Enter' && this.dialogFormVisible) {
                this.submitForm('ruleForm')
            }
        },
        selectDatabase(args) {
            this.dialogFormVisible = true;
            if (args && typeof args === 'object') {
                const newRules = {}
                for (const [key, value] of Object.entries(args)) {
                    if (key === 'properties' && Array.isArray(value)) {
                        for (const {key: propKey, value: propValue, label, required = false} of value) {
                            this.form[propKey] = propValue
                            newRules[propKey] = [{
                                required,
                                message: `${label}不能为空`,
                                trigger: 'blur'
                            }]
                        }
                        this.properties = value;
                    } else {
                        this.form[key] = value;
                    }
                }
                this.rules = newRules;
            }
        },
        submitForm(formName) {
            this.$refs[formName].validate((valid) => {
                if (valid) {
                    this.connection()
                } else {
                    return false;
                }
            });
        },
        handleClose() {
            this.$nextTick(() => {
                if (this.$refs.ruleForm) {
                    this.$refs.ruleForm.clearValidate();
                }
            });
        },
        handleClosed() {
            this.form = {};
            this.rules = {};
            this.properties = [];
        },
        connection() {
            this.loading = true
            connectDatabase(this.form).then(res => {
                if (res.data.code === 200) {
                    this.showMessage('success', res.data.message)
                    setTimeout(() => {
                        this.$router.push('/document')
                    }, 500)
                } else {
                    this.showMessage('error', res.data.message)
                }
                this.loading = false
            }).catch(err => {
                this.showMessage('error', err.message)
                this.loading = false
            })
        },
        showMessage(type, message) {
            ElMessage({
                message: message,
                type: type,
            });
        },
        getDatabaseConfig() {
            getDatabaseConfig().then(res => {
                if (res.data.code === 200) {
                    this.databases = JSON.parse(res.data.data);
                } else {
                    this.showMessage('error', res.data.message)
                }
            }).catch(err => {
                this.showMessage('error', err.message)
            })
        }
    }
}
</script>
