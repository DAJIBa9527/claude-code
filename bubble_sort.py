"""
冒泡排序实现
"""
import sys
import os

# 解决 Windows 终端中文乱码：强制使用 UTF-8 输出
if sys.platform == "win32":
    os.environ["PYTHONIOENCODING"] = "utf-8"
    sys.stdout.reconfigure(encoding="utf-8")
    sys.stderr.reconfigure(encoding="utf-8")


def bubble_sort(arr):
    """对列表进行升序冒泡排序

    参数:
        arr: 待排序的列表

    返回:
        排序后的新列表

    异常:
        TypeError: 输入不是列表或包含不可比较的元素
        ValueError: 输入为空列表
    """
    if not isinstance(arr, list):
        raise TypeError(f"输入必须是列表，当前类型: {type(arr).__name__}")
    if len(arr) == 0:
        raise ValueError("输入列表不能为空")

    # 尝试比较元素，捕获不可比较类型的错误
    try:
        _ = arr[0] < arr[0]
    except TypeError:
        raise TypeError("列表中的元素必须支持比较操作（如 < >）")

    # 创建副本，不修改原列表
    result = arr[:]
    n = len(result)

    for i in range(n - 1):
        # 标记本轮是否发生交换，若无则说明已有序，提前退出
        swapped = False
        for j in range(n - 1 - i):
            if result[j] > result[j + 1]:
                result[j], result[j + 1] = result[j + 1], result[j]
                swapped = True
        if not swapped:
            break

    return result


if __name__ == "__main__":
    # 正常用例
    data = [64, 34, 25, 12, 22, 11, 90]
    print(f"原始: {data}")
    print(f"排序: {bubble_sort(data)}")

    # 错误处理演示
    for bad_input in ([], "not a list", [1, "two", 3]):
        try:
            bubble_sort(bad_input)
        except (TypeError, ValueError) as e:
            print(f"错误: {e}")
