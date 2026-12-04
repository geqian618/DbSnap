<template>
    <section class="panel-card">
        <header class="panel-card__header">
            <h3 class="panel-card__title">文档格式设置</h3>
            <button class="text-btn" type="button" @click="$emit('reset')">恢复默认</button>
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
    </section>
</template>

<script setup>
defineProps({
    formatStyle: {
        type: Object,
        required: true
    }
})
defineEmits(['reset'])
</script>
