<template>
    <section class="panel-card">
        <header class="panel-card__header">
            <div class="panel-card__heading">
                <h3 class="panel-card__title">表格列编辑</h3>
                <p class="panel-card__desc">勾选的列会出现在文档表格中，拖拽可调整顺序</p>
            </div>
            <button class="text-btn" type="button" @click="$emit('reset')">恢复默认</button>
        </header>

        <div class="panel-card__body">
            <div class="column-grid">
                <div class="column-item" v-for="(item, index) in allColumns"
                     :key="item.value"
                     :class="{dragging: index === dragIndex}"
                     @dragover.prevent="dragOver(index)"
                     @drop.prevent="dropItem"
                     @dragend="dragEnd">
                    <span class="column-order">{{ index + 1 }}</span>
                    <span class="drag-handle" title="拖拽排序" draggable="true"
                          @dragstart="dragStart(index, $event)"></span>
                    <el-checkbox class="column-check"
                                 :model-value="defaultColumns.includes(item.value)"
                                 @change="value => toggleColumn(item, value)"></el-checkbox>
                    <input class="column-input" v-model="item.label"
                           :placeholder="placeholderMap[item.value]"/>
                </div>
            </div>
        </div>
    </section>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
    allColumns: {
        type: Array,
        required: true
    },
    defaultColumns: {
        type: Array,
        required: true
    },
    placeholderMap: {
        type: Object,
        required: true
    }
})
defineEmits(['reset'])

const dragIndex = ref(-1)

// 配置即时生效：直接修改父组件传入的响应式数组，由父组件统一监听并持久化
function toggleColumn(item, checked) {
    if (checked) {
        if (!props.defaultColumns.includes(item.value)) {
            props.defaultColumns.push(item.value)
        }
    } else {
        const index = props.defaultColumns.indexOf(item.value)
        if (index !== -1) {
            props.defaultColumns.splice(index, 1)
        }
    }
}

function dragStart(index, event) {
    dragIndex.value = index
    // Firefox 需要显式设置 dataTransfer 才能启动拖拽
    if (event && event.dataTransfer) {
        event.dataTransfer.effectAllowed = 'move'
        event.dataTransfer.setData('text/plain', String(index))
    }
}

function dragOver(index) {
    // 拖拽经过其他项时实时交换位置
    if (dragIndex.value !== -1 && dragIndex.value !== index) {
        const moved = props.allColumns.splice(dragIndex.value, 1)[0]
        props.allColumns.splice(index, 0, moved)
        dragIndex.value = index
    }
}

function dropItem() {
    syncOrder()
}

function dragEnd() {
    dragIndex.value = -1
    syncOrder()
}

function syncOrder() {
    props.allColumns.forEach((item, index) => {
        item.order = index + 1
    })
}
</script>
