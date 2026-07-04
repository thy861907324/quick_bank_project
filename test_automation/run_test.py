"""快捷支付自动化测试运行入口

用法:
    python run_test.py                          # 运行全部测试
    python run_test.py -m smoke                 # 只跑冒烟测试
    python run_test.py -m contract              # 只跑签约模块
    python run_test.py -k PAY_001               # 按用例ID运行
    python run_test.py -f contract/test_contract_sign.py  # 按文件运行
"""
import os
import sys
import argparse
import subprocess


def run_tests(args):
    pytest_cmd = [
        sys.executable, "-m", "pytest",
        "tests/",
        "-v",
        "--tb=short",
    ]

    if args.mark:
        pytest_cmd.extend(["-m", args.mark])

    if args.test_file:
        pytest_cmd.append(f"tests/{args.test_file}")

    if args.test_case:
        pytest_cmd.append(f"-k={args.test_case}")

    # 报告输出
    os.makedirs("reports/html", exist_ok=True)
    os.makedirs("reports/junit", exist_ok=True)
    os.makedirs("reports/logs", exist_ok=True)

    pytest_cmd.extend([
        "--html=reports/html/report.html",
        "--self-contained-html",
        "--junitxml=reports/junit/junit-report.xml",
    ])

    print(f"执行命令: {' '.join(pytest_cmd)}")

    try:
        result = subprocess.run(
            pytest_cmd,
            cwd=os.path.dirname(os.path.abspath(__file__)),
            timeout=300,
        )
        return result.returncode
    except subprocess.TimeoutExpired:
        print("测试超时!")
        return -1


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="快捷支付自动化测试运行器")
    parser.add_argument("-m", "--mark", help="运行指定标记的测试用例 (smoke/regression/contract/payment/refund/order)")
    parser.add_argument("-f", "--test-file", help="运行指定测试文件 (相对 tests/ 目录)")
    parser.add_argument("-k", "--test-case", help="按用例ID或名称过滤运行")

    args = parser.parse_args()
    exit_code = run_tests(args)
    sys.exit(exit_code)
