import urllib.request, urllib.parse, http.cookiejar, re, time, json, subprocess

B = 'http://127.0.0.1:8080/student-info-system'
MYSQL = 'D:/MySql/bin/mysql.exe'
results = []


def sql(q):
    r = subprocess.run([MYSQL, '-uroot', '-p123456', '-N', '-e', q], capture_output=True, text=True)
    return r.stdout.strip()


def opener():
    cj = http.cookiejar.CookieJar()
    return urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cj))


def login(u, p):
    op = opener()
    r = op.open(B + '/login', urllib.parse.urlencode({'username': u, 'password': p}).encode())
    return op, r


def get(op, path):
    r = op.open(B + path)
    return r.status, r.geturl(), r.read().decode('utf-8', 'replace')


def post(op, path, data):
    r = op.open(B + path, urllib.parse.urlencode(data, doseq=True).encode())
    return r.status, r.geturl(), r.read().decode('utf-8', 'replace')


def rec(cid, name, cond, expect, actual, ok):
    results.append({'id': cid, 'name': name, 'cond': cond, 'expect': expect, 'actual': actual, 'ok': bool(ok)})
    print(('PASS' if ok else 'FAIL'), cid, '|', actual)


admin, r = login('admin', 'admin123')
rec('C01', '管理员登录', 'admin / admin123', '进入 /index', '跳转 ' + r.geturl().split('/student-info-system')[-1].split(';')[0], '/index' in r.geturl())

s, u, h = post(opener(), '/login', {'username': 'admin', 'password': 'admin999'})
rec('C02', '错误密码拦截', 'admin / admin999', '提示密码错误', '提示：' + ('密码错误' if '密码错误' in h else '无'), '密码错误' in h)

s, u, h = post(opener(), '/login', {'username': 'admin', 'password': 'admin'})
rec('C03', '错误密码拦截（短密码）', 'admin / admin', '提示密码错误', '提示：' + ('密码错误' if '密码错误' in h else '无'), '密码错误' in h)

r = opener().open(B + '/student')
rec('C04', '未登录跳转', '未登录请求 /student', '跳转登录页', '跳转 ' + r.geturl().split('/student-info-system')[-1].split(';')[0], '/login' in r.geturl())

stu, r = login('S2023001', '123456')
r = stu.open(B + '/student')
rec('C05', '学生越权拦截', 'S2023001 请求 /student', '跳转无权限页', '跳转 ' + r.geturl().split('/student-info-system')[-1].split(';')[0], '/forbidden' in r.geturl())

s, u, h = get(stu, '/my/scores')
rows = len(re.findall(r'S2023\d{3}', h))
mine = sql("select count(*) from student_info_system.score where student_id=1")
courses = sorted(set(re.findall(r'K0\d{2}', h)))
other = sql("select course_no from student_info_system.score sc join course c on c.id=sc.course_id where sc.student_id=1") 
rec('C06', '学生成绩数据范围', 'S2023001 访问 /my/scores', '只显示本人 %s 条成绩' % mine, '页面课程 %s，共 %s 行' % (','.join(courses), rows), str(len(courses)) == mine)

s, u, h = get(admin, '/student')
nums = sorted(set(re.findall(r'S2023\d{3}', h)))
rec('C07', '学生列表分页', '默认第 1 页（共 12 条）', '每页 8 条', '第 1 页 %d 条' % len(nums), len(nums) == 8)
s, u, h2 = get(admin, '/student?pageNum=2')
rec('C08', '学生列表第 2 页', 'pageNum=2', '剩余 4 条', '第 2 页 %d 条' % len(set(re.findall(r'S2023\d{3}', h2))), len(set(re.findall(r'S2023\d{3}', h2))) == 4)

s, u, h = get(admin, '/student?keyword=' + urllib.parse.quote('张'))
nums = sorted(set(re.findall(r'S2023\d{3}', h)))
rec('C09', '姓名条件查询', 'keyword=张', '仅返回张浩然', '返回 ' + ','.join(nums), nums == ['S2023003'])

s, u, h = post(admin, '/student/save', {'studentNo': 'S2023999', 'name': '测试学生', 'gender': '男', 'classId': '1', 'status': '1'})
n = sql("select count(*) from student_info_system.student where student_no='S2023999'")
rec('C10', '新增学生', '新增学号 S2023999', '数据库新增 1 条', '库中记录数 %s' % n, n == '1')

sid = sql("select id from student_info_system.student where student_no='S2023999'")
post(admin, '/student/delete', {'id': sid})
n = sql("select count(*) from student_info_system.student where student_no='S2023999'")
rec('C11', '删除学生', '删除 S2023999', '数据库记录清零', '库中记录数 %s' % n, n == '0')

r = admin.open(B + '/student/export')
csv = r.read().decode('utf-8-sig').strip().splitlines()
rec('C12', '导出 CSV', '管理员导出学生名单', '数据行 = 12', 'CSV %d 行，数据 %d 行' % (len(csv), len(csv) - 1), len(csv) - 1 == 12)

s, u, h = post(admin, '/student/save', {'studentNo': 'S2023001', 'name': '重复学号', 'gender': '男', 'classId': '1', 'status': '1'})
rec('C13', '学号唯一校验', '新增已存在的 S2023001', '提示学号已存在', '提示：' + ('学号 S2023001 已存在' if 'S2023001 已存在' in h else '无'), 'S2023001 已存在' in h)

s, u, h = post(admin, '/class/delete', {'id': '1'})
rec('C14', '班级删除保护', '删除在册 3 人的计算机2301', '拒绝并提示', '提示：' + ('该班级下还有学生，不能删除' if '该班级下还有学生' in h else '无'), '该班级下还有学生' in h)

s, u, h = post(admin, '/teacher/save', {'teacherNo': 't001', 'name': '重复工号', 'gender': '男', 'title': '讲师', 'dept': '计算机'})
rec('C15', '工号唯一校验', '新增已存在的 t001', '提示工号已存在', '提示：' + ('工号 t001 已存在' if 't001 已存在' in h else '无'), 't001 已存在' in h)

s, u, h = post(admin, '/course/save', {'courseNo': 'K001', 'courseName': '重复编号', 'credit': '3', 'hours': '48', 'courseType': '必修', 'teacherId': '1', 'semester': '2026-2027-1', 'capacity': '40'})
rec('C16', '课程编号唯一校验', '新增已存在的 K001', '提示课程编号已存在', '提示：' + ('课程编号 K001 已存在' if 'K001 已存在' in h else '无'), 'K001 已存在' in h)

s, u, h = get(admin, '/course')
rec('C17', '课程容量展示', '访问 /course', '显示已选/容量', '出现 %d 组数字' % len(re.findall(r'(\d+)\s*/\s*(\d+)', h)), len(re.findall(r'(\d+)\s*/\s*(\d+)', h)) >= 8)

s, u, h = post(stu, '/my/select', {'courseId': '6'})
n = sql("select count(*) from student_info_system.course_selection where student_id=1 and course_id=6")
rec('C18', '学生选课', 'S2023001 选课程 6', '选课记录新增 1 条', '库中记录数 %s' % n, n == '1')

s, u, h = post(stu, '/my/select', {'courseId': '6'})
n = sql("select count(*) from student_info_system.course_selection where student_id=1 and course_id=6")
rec('C19', '重复选课拦截', 'S2023001 再选课程 6', '提示已选过且记录仍 1 条', '记录数 %s，提示：%s' % (n, '已经选过该课程' if '已经选过该课程' in h else '无'), n == '1' and '已经选过该课程' in h)

s, u, h = post(stu, '/my/drop', {'courseId': '6'})
n = sql("select count(*) from student_info_system.course_selection where student_id=1 and course_id=6")
rec('C20', '学生退课', 'S2023001 退课程 6', '记录删除', '库中记录数 %s' % n, n == '0')

s, u, h = post(admin, '/score/save', {'courseId': '1', 'studentIds': ['1'], 'usualScores': ['91'], 'examScores': ['89']})
v = sql("select total_score from student_info_system.score where student_id=1 and course_id=1")
rec('C21', '总评计算与入库', '学生 1 课程 1：91 / 89', '总评 89.6', '库中 total_score = %s' % v, v == '89.6')

s, u, h = post(admin, '/score/save', {'courseId': '1', 'studentIds': ['2'], 'usualScores': ['101'], 'examScores': ['80']})
v = sql("select total_score from student_info_system.score where student_id=2 and course_id=1")
rec('C22', '分数范围校验', '录入平时分 101', '拒绝并提示 0—100', '提示：%s，库中值 %s' % ('成绩必须在 0—100 之间' if '0—100' in h else '无', v), '0—100' in h and v != '112.7')

s, u, h = post(stu, '/my/drop', {'courseId': '1'})
n = sql("select count(*) from student_info_system.course_selection where student_id=1 and course_id=1")
rec('C23', '已录成绩禁退课', 'S2023001 退已录成绩的课程 1', '拒绝并提示', '记录数 %s，提示：%s' % (n, '该课程已录入成绩' if '该课程已录入成绩' in h else '无'), n == '1' and '该课程已录入成绩' in h)

r = urllib.request.urlopen(B + '/css/app.css')
rec('C24', '静态资源映射', '请求 /css/app.css', '200 且为 CSS', '%d，%s' % (r.status, r.headers.get('Content-Type')), r.status == 200)

before = int(sql("select count(*) from student_info_system.sys_log") or 0)
post(admin, '/score/delete', {'id': sql("select id from student_info_system.score where student_id=1 and course_id=1 limit 1")})
after = int(sql("select count(*) from student_info_system.sys_log") or 0)
rec('C25', '操作日志留痕', '管理员删除一条成绩', 'sys_log 新增记录', '%d → %d' % (before, after), after > before)

batch = []
for i in range(1, 13):
    batch.append((str(i), str(70 + i % 10), str(80 + i % 5)))
data = {'courseId': '2', 'studentIds': [b[0] for b in batch], 'usualScores': [b[1] for b in batch], 'examScores': [b[2] for b in batch]}
times = []
for _ in range(3):
    t0 = time.time()
    post(admin, '/score/save', data)
    times.append(round((time.time() - t0) * 1000))
n = sql("select count(*) from student_info_system.score where course_id=2")
rec('C26', '批量录入成绩', '课程 2 一次提交 12 人', '全部入库', '库中 %s 条，耗时 %s ms' % (n, times), n == '12')

with open(r'D:\实训项目\_test3.json', 'w', encoding='utf-8') as f:
    json.dump(results, f, ensure_ascii=False, indent=1)
print('total', len(results), 'pass', sum(1 for x in results if x['ok']), 'batch_ms', times)