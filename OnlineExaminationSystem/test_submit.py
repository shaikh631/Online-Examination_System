import requests

s = requests.Session()
# Login
resp = s.post("http://localhost:8080/OnlineExaminationSystem/api/auth/login", data={"userType": "Student", "username": "student1", "password": "student123"})
print("Login:", resp.json())

# Submit Exam 1
resp2 = s.post("http://localhost:8080/OnlineExaminationSystem/SubmitExamServlet", data={"examId": "1", "answer_1": "2"})
print("Submit Redirected to:", resp2.url)

# Check Results
resp3 = s.get("http://localhost:8080/OnlineExaminationSystem/api/student/results")
print("Results:", resp3.json())
