#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
批量添加Java代码注释的脚本
为Java文件添加标准的JavaDoc注释
"""

import os
import re
from pathlib import Path

def add_class_comment(file_path, class_name):
    """为类添加JavaDoc注释"""
    # 读取文件内容
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 检查是否已有类注释
    if '/**' in content and 'class ' + class_name in content:
        # 查找类定义前的注释
        pattern = r'(\/\*\*.*?\*\/)\s*(public\s+(class|interface|enum)\s+' + class_name + r')'
        if re.search(pattern, content, re.DOTALL):
            return content  # 已有注释，跳过
    
    # 查找类定义
    pattern = r'(public\s+(class|interface|enum)\s+' + class_name + r')'
    match = re.search(pattern, content)
    if not match:
        return content
    
    # 生成类注释
    comment = f'''/**
 * {class_name}
 * 
 * @author sky
 * @since 2024-01-01
 */
'''
    
    # 插入注释
    start_pos = match.start()
    # 查找前面的导入语句结束位置
    lines = content[:start_pos].split('\n')
    insert_pos = start_pos
    
    # 在类定义前插入注释
    new_content = content[:insert_pos] + comment + content[insert_pos:]
    return new_content

def add_method_comment(file_path, method_name, method_signature):
    """为方法添加JavaDoc注释"""
    # 读取文件内容
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 检查是否已有方法注释
    if f'/**\n     * {method_name}' in content:
        return content  # 已有注释，跳过
    
    # 查找方法定义
    pattern = re.escape(method_signature)
    match = re.search(pattern, content)
    if not match:
        return content
    
    # 生成方法注释
    comment = f'''    /**
     * {method_name}
     *
     * @param 
     * @return 
     */
'''
    
    # 插入注释
    start_pos = match.start()
    new_content = content[:start_pos] + comment + content[start_pos:]
    return new_content

def process_java_file(file_path):
    """处理单个Java文件"""
    print(f'处理文件: {file_path}')
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 提取类名
        class_match = re.search(r'public\s+(class|interface|enum)\s+(\w+)', content)
        if not class_match:
            return
        
        class_type = class_match.group(1)
        class_name = class_match.group(2)
        
        # 为类添加注释
        if not (f'/**\n * {class_name}' in content or f'/**\n * {class_name}' in content):
            # 查找类定义位置
            class_pattern = rf'public\s+{class_type}\s+{class_name}'
            match = re.search(class_pattern, content)
            if match:
                # 检查前面是否有注释
                before_class = content[:match.start()]
                if '/**' not in before_class[-500:]:  # 检查前500个字符
                    # 添加类注释
                    comment = f'''/**
 * {class_name}
 * 
 * @author sky
 * @since 2024-01-01
 */
'''
                    content = content[:match.start()] + comment + content[match.start():]
        
        # 写入文件
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(content)
            
        print(f'  ✓ 已处理: {class_name}')
        
    except Exception as e:
        print(f'  ✗ 处理失败: {e}')

def main():
    """主函数"""
    base_dir = Path('sky-take-out')
    
    # 查找所有Java文件
    java_files = list(base_dir.rglob('*.java'))
    
    print(f'找到 {len(java_files)} 个Java文件')
    
    # 处理每个文件
    for java_file in java_files:
        # 跳过测试文件
        if 'test' in str(java_file):
            continue
        process_java_file(java_file)
    
    print('\n处理完成！')

if __name__ == '__main__':
    main()

