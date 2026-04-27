import requests

s = requests.Session()
# Login via AuthApiServlet
resp = s.post("http://localhost:8080/OnlineExaminationSystem/api/auth/login", data={"username": "student1", "password": "student123", "userType": "Student"})
print("Login:", resp.status_code, resp.text)

# Attempt to submit
resp2 = s.post("http://localhost:8080/OnlineExaminationSystem/SubmitExamServlet", data={"examId": "1", "answer_1": "2"})
print("Submit Status:", resp2.status_code)
print("Redirect URL:", resp2.url)

# Check results
resp3 = s.get("http://localhost:8080/OnlineExaminationSystem/api/student/results")
print("Results:", resp3.status_code, resp3.text)
