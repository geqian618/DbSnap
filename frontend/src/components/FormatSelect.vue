<template>
    <el-dropdown class="unselectable format-dropdown" trigger="click"
                 @command="onCommand"
                 @visible-change="visible = $event">
        <span class="el-dropdown-link format-dropdown-link">
            <span class="format-dropdown-text">{{ currentDocumentType.name }}</span>
            <el-icon class="arrow" :size="12" :class="{'is-open': visible}">
                <ArrowDown/>
            </el-icon>
        </span>
        <template #dropdown>
            <el-dropdown-menu class="format-dropdown-menu">
                <el-dropdown-item v-for="item in documentTypes"
                                  :key="item.type"
                                  :command="item.type"
                                  :class="{'is-active': modelValue === item.type}">
                    <img class="format-option-icon" :src="item.icon" :alt="item.name"/>
                    <span class="format-option-name">{{ item.name }}</span>
                    <el-icon v-if="modelValue === item.type" class="check">
                        <Check/>
                    </el-icon>
                </el-dropdown-item>
            </el-dropdown-menu>
        </template>
    </el-dropdown>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ArrowDown, Check } from '@element-plus/icons-vue'
import { DOCUMENT_TYPES, DOCUMENT_TYPE_STORAGE_KEY } from '../constants'

const props = defineProps({
    modelValue: {
        type: String,
        default: 'word'
    }
})
const emit = defineEmits(['update:modelValue'])

const visible = ref(false)

const documentTypes = DOCUMENT_TYPES

const currentDocumentType = computed(() => {
    return documentTypes.find(item => item.type === props.modelValue) || documentTypes[0]
})

function onCommand(type) {
    emit('update:modelValue', type)
    localStorage.setItem(DOCUMENT_TYPE_STORAGE_KEY, type)
}
</script>
