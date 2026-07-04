import os
import sys
import subprocess
import argparse


def run_tests(args):
    pytest_cmd = [
        "pytest",
        "tests/",
        "-v",
        "--tb=short"
    ]
    
    if args.mark:
        pytest_cmd.extend(["-m", args.mark])
    
    if args.html_report:
        pytest_cmd.extend(["--html=report.html", "--self-contained-html"])
    
    if args.allure_report:
        pytest_cmd.extend(["--alluredir=allure-results"])
    
    if args.test_file:
        pytest_cmd.append(f"tests/{args.test_file}")
    
    if args.test_case:
        pytest_cmd.append(f"-k {args.test_case}")
    
    print(f"执行命令: {' '.join(pytest_cmd)}")
    
    try:
        result = subprocess.run(
            pytest_cmd,
            cwd=os.path.dirname(os.path.abspath(__file__)),
            capture_output=True,
            text=True,
            timeout=300
        )
        
        print("\n=== 测试输出 ===")
        print("STDOUT:", result.stdout)
        print("STDERR:", result.stderr)
        print("返回码:", result.returncode)
        
        if args.allure_report:
            print("\n=== 生成Allure报告 ===")
            try:
                subprocess.run(
                    ["allure", "generate", "allure-results", "-o", "allure-report", "--clean"],
                    cwd=os.path.dirname(os.path.abspath(__file__)),
                    capture_output=True,
                    text=True
                )
                print("Allure报告已生成: allure-report/index.html")
            except FileNotFoundError:
                print("警告: allure命令未找到，请确保已安装allure")
        
        return result.returncode
    except subprocess.TimeoutExpired:
        print("测试超时!")
        return -1


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="快捷支付自动化测试运行器")
    
    parser.add_argument("-m", "--mark", help="运行指定标记的测试用例")
    parser.add_argument("-f", "--test-file", help="运行指定测试文件")
    parser.add_argument("-k", "--test-case", help="运行指定测试用例")
    parser.add_argument("-hml", "--html-report", action="store_true", help="生成HTML报告")
    parser.add_argument("-allure", "--allure-report", action="store_true", help="生成Allure报告")
    
    args = parser.parse_args()
    
    exit_code = run_tests(args)
    sys.exit(exit_code)