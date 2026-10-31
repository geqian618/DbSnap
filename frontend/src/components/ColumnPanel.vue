<template>
    <section class="panel-card">
        <header class="panel-card__header">
            <div class="panel-card__heading">
                <h3 class="panel-card__title">表格列编辑</h3>
                <p class="panel-card__desc">勾选的列会出现在文档表格中，拖拽可调整顺序</p>
            </div>
            <button class="panel-card__close" type="button" title="关闭" @click="$emit('close')">
                <el-icon :size="16"><Close/></el-icon>
            </button>
        </header>

        <div class="panel-card__body">
            <div class="column-grid">
                <div class="column-item" v-for="(item, index) in tempColumns"
                     :key="item.value"
                     :class="{dragging: index === dragIndex}"
                     @dragover.prevent="dragOver(index)"
                     @drop.prevent="dropItem"
                     @dragend="dragEnd">
                    <span class="column-order">{{ index + 1 }}</span>
                    <span class="drag-handle" title="拖拽排序" draggable="true"
                          @dragstart="dragStart(index, $event)"></span>
                    <el-checkbox class="column-check"
                                 :model-value="tempDefaultColumns.includes(item.value)"
                                 @change="value => toggleColumn(item, value)"></el-checkbox>
                    <input class="column-input" v-model="item.label"
                           :placeholder="placeholderMap[item.value]"/>
                </div>
            </div>
        </div>

        <footer class="panel-card__footer">
            <button class="text-btn" type="button" @click="$emit('reset')">恢复默认</button>
            <div class="footer-spacer"></div>
            <button class="btn btn-outline" type="button" @click="cancel">取消</button>
            <button class="btn btn-primary" type="button" @click="save">确定</button>
        </footer>
    </section>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Close } from '@element-plus/icons-vue'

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
const emit = defineEmits(['close', 'save', 'reset'])

const tempColumns = ref([])
const tempDefaultColumns = ref([])
const dragIndex = ref(-1)

// 父组件重载/保存列配置后同步本地编辑副本
watch(() => [props.allColumns, props.defaultColumns], resetColumns, {immediate: true, deep: true})

function resetColumns() {
    tempColumns.value = JSON.parse(JSON.stringify(props.allColumns))
    tempDefaultColumns.value = [...props.defaultColumns]
}

function toggleColumn(item, checked) {
    if (checked) {
        if (!tempDefaultColumns.value.includes(item.value)) {
            tempDefaultColumns.value.push(item.value)
        }
    } else {
        tempDefaultColumns.value = tempDefaultColumns.value.filter(value => value !== item.value)
    }
}

function cancel() {
    resetColumns()
    emit('close')
}

function save() {
    syncOrder()
    emit('save', {
        allColumns: JSON.parse(JSON.stringify(tempColumns.value)),
        defaultColumns: [...tempDefaultColumns.value]
    })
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
        const moved = tempColumns.value.splice(dragIndex.value, 1)[0]
        tempColumns.value.splice(index, 0, moved)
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
    tempColumns.value.forEach((item, index) => {
        item.order = index + 1
    })
}
</script>
