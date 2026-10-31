<template>
    <section class="panel-card">
        <header class="panel-card__header">
            <h3 class="panel-card__title">文档格式</h3>
            <button class="panel-card__close" type="button" title="关闭" @click="$emit('close')">
                <el-icon :size="16"><Close/></el-icon>
            </button>
        </header>

        <div class="panel-card__body">
            <div class="format-block">
                <h4 class="format-block__title">数据库名称</h4>
                <div class="format-row">
                    <span class="format-row__label">名称格式</span>
                    <el-input v-model="formatStyle.database.format" class="mono-input" placeholder="留空则不显示数据库名称"></el-input>
                </div>
                <div class="format-row">
                    <span class="format-row__label">字体大小</span>
                    <el-slider class="font-slider" :min="1" :max="200" v-model="formatStyle.database.fontSize"></el-slider>
                </div>
                <div class="format-row">
                    <span class="format-row__label">字体样式</span>
                    <el-checkbox v-model="formatStyle.database.bold">加粗</el-checkbox>
                </div>
            </div>

            <div class="format-block">
                <h4 class="format-block__title">表名称</h4>
                <div class="format-row">
                    <span class="format-row__label">名称格式</span>
                    <el-input v-model="formatStyle.table.format" class="mono-input" placeholder="留空则不显示表名称"></el-input>
                </div>
                <div class="format-row">
                    <span class="format-row__label">字体大小</span>
                    <el-slider class="font-slider" :min="1" :max="200" v-model="formatStyle.table.fontSize"></el-slider>
                </div>
                <div class="format-row">
                    <span class="format-row__label">字体样式</span>
                    <el-checkbox v-model="formatStyle.table.bold">加粗</el-checkbox>
                </div>
            </div>

            <div class="format-block">
                <h4 class="format-block__title">文件名称</h4>
                <div class="format-row">
                    <span class="format-row__label">名称格式</span>
                    <el-input v-model="formatStyle.fileName" class="mono-input" placeholder="数据库文档_yyyy-MM-dd"></el-input>
                </div>
            </div>
        </div>

        <footer class="panel-card__footer">
            <button class="text-btn" type="button" @click="$emit('reset')">恢复默认</button>
            <div class="footer-spacer"></div>
            <button class="btn btn-outline" type="button" @click="$emit('cancel')">取消</button>
            <button class="btn btn-primary" type="button" @click="$emit('save')">确定</button>
        </footer>
    </section>
</template>

<script setup>
import { Close } from '@element-plus/icons-vue'

defineProps({
    formatStyle: {
        type: Object,
        required: true
    }
})
defineEmits(['close', 'save', 'cancel', 'reset'])
</script>
