import { useEffect, useState, useReducer } from "react";

import {Alert, Container, Navbar, Button, Image, FormSelect} from "react-bootstrap";
import { Link, useLocation, useNavigate } from "react-router-dom";
import axios from "axios";
import "bootstrap/dist/css/bootstrap.min.css";

import AuthedRoutes from "./routes/AuthedRoutes.jsx";
import UnauthedRoutes from "./routes/UnauthedRoutes.jsx";

const App = () => {
	/**
	 * This component handles routing and authentication
	 * 
	 * @param {string} token - Token for an authenticated user.
	 * @param {string} errorMessage - Message displayed when theres an error.
	 * @param {Array} initialAssessments - Lists of assessments. 
	 * @param {Array} initialModules - List of modules.
	 * @param {Function} assessmentReducer - manages different assessment arrays.
	 * @param {Function} moduleReducer - manages different module arrays.
	 * 
	 */
	const [token, setToken] = useState("");
	const [errorMessage, setErrorMessage] = useState("");

	const [user, setUser] = useState(() => {});

	// handles unknown errors from api requests
	const errorHandler = (error) => {
		console.dir(error);
		setErrorMessage(error.response.data.message ?? "An unknown error occurred");
		if (error.response.data.errors) {
			return Promise.reject(error.response.data.errors);
		}
	};

	// api url base for requests
	const BASE_URL = "http://localhost:8080";

	const authorisedRequest = (url, method, data = {}) =>
		axios({
			method,
			url: `${BASE_URL}${url}`,
			data,
			headers: {
				Authorization: `Bearer ${token}`,
			},
		}).catch(errorHandler);

	// handles storing login data once api works
	const loginHandler = ({ data }) => {
		setToken(data.token);
		setUser(data.user);
		setErrorMessage("");
		if (user.modules) {
			localStorage.setItem("modules", JSON.stringify(client.getMyModules()));
		}
		nav("/");
		localStorage.setItem("token", data.token);
		localStorage.setItem("user", JSON.stringify(data.user));
	};

	const MODULE_URL = `${BASE_URL}/api/modules`;
	const USER_URL = `${BASE_URL}/api/users`;
	const EXAM_URL = `${BASE_URL}/api/exams`;
	const COURSEWORK_URL = `${BASE_URL}/api/courseworks`;
	const TEST_URL = `${BASE_URL}/api/tests`;
	const EXTERNAL_EXAMINER_URL = `${BASE_URL}/api/external-examiner`;

	// axios based auth handler
	const client = {
		login: (data) =>
			axios({
				method: "POST",
				url: `${BASE_URL}/api/auth/login`,
				auth: data,
			})
				.then(loginHandler)
				.catch(errorHandler),
		addModule: (data) =>
			axios({
				method: "POST",
				url: `${BASE_URL}/api/modules`,
				auth:data,
			})
			    .catch(errorHandler),

		// MODULE REQUESTS
		getAllModules: () => authorisedRequest(`${MODULE_URL}`, "GET"),
		getMyModules: () => authorisedRequest(`${MODULE_URL}/my-modules`, "GET"),
		getModuleByCode: (moduleCode) => authorisedRequest(`${MODULE_URL}/${moduleCode}`, "GET"),
		createModule: (data) => authorisedRequest(`${MODULE_URL}`, "POST", data),
		updateModule: (moduleCode, data) => authorisedRequest(`${MODULE_URL}/${moduleCode}`, "PUT", data),
		deleteModule: (moduleCode) => authorisedRequest(`${MODULE_URL}/${moduleCode}`, "DELETE"),
		getAssessmentsForModule: (moduleCode) => authorisedRequest(`${MODULE_URL}/${moduleCode}/assessments`, "GET"),
		getStaffForModule: (moduleCode) => authorisedRequest(`${MODULE_URL}/${moduleCode}/staff`, "GET"),

		// COURSEWORK REQUESTS
		getAllCourseworks: () => authorisedRequest(`${COURSEWORK_URL}`, "GET"),
		getCourseworksByModule: (moduleCode) => authorisedRequest(`${COURSEWORK_URL}/module/${moduleCode}`, "GET"),
		getCourseworkById: (courseworkId) => authorisedRequest(`${COURSEWORK_URL}/${courseworkId}`, "GET"),
		createCoursework: (data) => authorisedRequest(`${COURSEWORK_URL}`, "POST", data),
		updateCoursework: (courseworkId, data) => authorisedRequest(`${COURSEWORK_URL}/${courseworkId}`, "PUT", data),
		deleteCoursework: (courseworkId) => authorisedRequest(`${COURSEWORK_URL}/${courseworkId}`, "DELETE"),

		// EXAM REQUESTS
		getAllExams: () => authorisedRequest(`${EXAM_URL}`, "GET"),
		getExamsByModule: (moduleCode) => authorisedRequest(`${EXAM_URL}/module/${moduleCode}`, "GET"),
		getExamById: (examId) => authorisedRequest(`${EXAM_URL}/${examId}`, "GET"),
		createExam: (data) => authorisedRequest(`${EXAM_URL}`, "POST", data),
		updateExam: (examId, data) => authorisedRequest(`${EXAM_URL}/${examId}`, "PUT", data),
		deleteExam: (examId) => authorisedRequest(`${EXAM_URL}/${examId}`, "DELETE"),

		// TEST REQUESTS
		getAllTests: () => authorisedRequest(`${TEST_URL}`, "GET"),
		getTestsByModule: (moduleCode) => authorisedRequest(`${TEST_URL}/module/${moduleCode}`, "GET"),
		getTestById: (testId) => authorisedRequest(`${TEST_URL}/${testId}`, "GET"),
		createTest: (data) => authorisedRequest(`${TEST_URL}`, "POST", data),
		updateTest: (testId, data) => authorisedRequest(`${TEST_URL}/${testId}`, "PUT", data),
		deleteTest: (testId) => authorisedRequest(`${TEST_URL}/${testId}`, "DELETE"),

		// USER REQUESTS
		getUserById: (userId) => authorisedRequest(`${USER_URL}/${userId}`, "GET"),
		updateUser: (userId, data) => authorisedRequest(`${USER_URL}/${userId}`, "PUT", data),
		createUser: (data) => authorisedRequest(`${USER_URL}`, "POST", data),
		deleteUser: (userId) => authorisedRequest(`${USER_URL}/${userId}`, "DELETE"),
		changePassword: (userId, data) => authorisedRequest(`${USER_URL}/${userId}/change-password`, "PUT", data),

		// EXTERNAL EXAMINER REQUESTS
		getExamsForExternalExaminer: (examinerId) => authorisedRequest(`${EXTERNAL_EXAMINER_URL}/${examinerId}/exams`, "GET"),
		submitFeedback: (examinerId, examId, data) => authorisedRequest(`${EXTERNAL_EXAMINER_URL}/${examinerId}/exams/${examId}/feedback`, "POST", data),
		getFeedbackForExam: (examinerId, examId) => authorisedRequest(`${EXTERNAL_EXAMINER_URL}/${examinerId}/exams/${examId}/feedback`, "GET"),

		// ASSESSMENT STATE REQUESTS
		getCurrentState: (assessmentId) => authorisedRequest(`/api/assessments/${assessmentId}/state`, "GET"),
		progressAssessmentState: (assessmentId, data) => authorisedRequest(`/api/assessments/${assessmentId}/progress`, "POST", data),
		getStateHistory: (assessmentId) => authorisedRequest(`/api/assessments/${assessmentId}/history`, "GET"),

		getAllAssessments: () => {
			return (client.getAllCourseworks).concat(client.getAllExams).concat(client.getAllTests);
		},
	};

	const nav = useNavigate();
	const location = useLocation();

	useEffect(() => {
		setErrorMessage("");
	}, [location.pathname]);

	// Function to log user out
	const logout = () => {
		setToken("");
		setUser({});
		localStorage.removeItem("token");
		localStorage.removeItem("user");
		nav("/");
	};

	return (
		<Container>
			{/* custom styles file */}
			<link rel={"stylesheet"} href={"/css/styles.css"} />

			{/* Header Bar across all pages */}
			<Navbar variant={"custom"}>
				<Link to={"https://sheffield.ac.uk"} target={"_blank"}>
					<Image
						src={"/imgs/uni-logo-white.png"}
						alt={"University Logo"}
						height={50}
						style={{ marginLeft: "5vw", marginRight: "10vw" }}
					/>
				</Link>

				<Link to={"/"} style={{ textDecoration: "none", color: "white" }}>
					<h2 style={{ marginBottom: "0", marginTop: "0" }}>Assessment Progress Tracker</h2>
				</Link>

				{ user && user.role === "module-lead" && (
				<Link
					style={{ marginLeft: "12vw", textDecoration: "none", borderRadius: "12px", marginRight: "12vw" }}
					to={"module/add"}
				>
					<Button variant={"flat"} type={"button"}>
						Add Module
					</Button>
				</Link>
				 )}

				<div className={"dropdown opt-drop"}>
					<p style={{justifySelf: "center", margin: 0}}>Options</p>
					<i className={"arrow"}></i>
					<div className={"dropdown-content"}>
						<Link
							className={"dropdown-btn"}
							style={{marginLeft: "auto", textDecoration: "none", borderRadius: "12px"}}
							to={"/about-us"}
						>

							<Button variant={"flat"} className={"ddb"} type="button">
								About Us
							</Button>
						</Link>

						<Link
							className={"dropdown-btn"}
							style={{marginLeft: "auto", textDecoration: "none", borderRadius: "12px"}}
							to={"/help"}
						>

							<Button variant={"flat"} className={"ddb"} type="button" /*disabled={token === ""}*/>
								Help
							</Button>
						</Link>

						{user && (
							<Link
								className={"dropdown-btn"}
								style={{marginLeft: "auto", textDecoration: "none", borderRadius: "12px"}}
								to={"/change-password"}
							>

								<Button variant={"flat"} className={"ddb"} type="button" /*disabled={token === ""}*/>
									Change Password
								</Button>
							</Link>
						)}

						{user && (
							<Link to={"/"}
								  className={"dropdown-btn"}
								  style={{textDecoration: "none", borderRadius: "12px"}}
							>
								<Button
									variant={"flat"}
									className={"ddb"}
									onClick={logout}
									disabled={token === ""}
								>
									Logout
								</Button>
							</Link>
						)}
					</div>
				</div>
			</Navbar>

			{/* Error message alert box */}
			{errorMessage !== "" && (
				<Alert className='content' variant='danger'>
					{errorMessage}
				</Alert>
			)}

			{/* Checks whether to use authenticated routes or not */}
			{token === "" ? (
				<UnauthedRoutes client={client} />
			) : (
				<AuthedRoutes user={user} client={client} logout={logout} />
			)}
		</Container>
	);
};

export default App;
