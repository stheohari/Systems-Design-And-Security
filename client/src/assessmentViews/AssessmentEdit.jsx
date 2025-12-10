import { useContext } from "react";
import { Form, Button } from "react-bootstrap";
import {Link} from "react-router-dom";
import { AssessmentContext, AssessmentDispatchContext } from "../contexts/AssessmentContext.jsx";

const AssessmentEdit = () => {
	/**
	 * This contains the forms for editing and adding assessments
	 * 
	 * @param {Array} assessments - Gets the assessment context.
	 * @param {Function} dispatch - Gets the assessment dispatch context. 
	 * @param {boolean} isNew - Returns true if the pathname includes add and false if not.
	 * @param {string} code - the module code. 
	 * @param {null|string} index - Assessment code if edit assessment, null if not. 
	 * @param {Function} update - Function that dispatchs add assessment if isNew is true.
	 * @param {Function} deleteAss - Function that deletes the selected assessment. 
	 */
	const assessments = useContext(AssessmentContext);
	const dispatch = useContext(AssessmentDispatchContext);
	const isNew = window.location.pathname.includes("add");

	const pathParts = window.location.pathname.split("/");
	const assessment = assessments.filter((assess) => assess[0] === pathParts[pathParts.length - (isNew ? 1 : 2)]);
	console.log(assessment);
	const code = pathParts[2];
	const index = isNew ? null : assessment[0][0];

	const update = () => {
		if (isNew) {
			dispatch(assessments, {
				type: "ADD_ASSESSMENT",
				payload: {
					title: document.getElementById("assessmentTitle")?.value,
					type: document.getElementById("assessmentType")?.value,
					dueDate: document.getElementById("assessmentDueDate")?.value,
				},
			});
		} else {
			dispatch(assessments, {
				type: "EDIT_ASSESSMENT",
				payload: {
					title: document.getElementById("assessmentTitle")?.value,
					type: document.getElementById("assessmentType")?.value,
					dueDate: document.getElementById("assessmentDueDate")?.value,
				},
			});
		}
	};

	const deleteAss = () => {
		if (!isNew) {
			dispatch(assessments, {
				type: "REMOVE_ASSESSMENT",
				payload: code,
			});
		}
	};

	if (isNew) {
		return (
			<Form
				className={"content assessment-view"}
				style={{
					display: "flex",
					flexDirection: "column",
					justifyContent: "space-between",
				}}
			>
				<h2>Add New Assessment</h2>
				<label htmlFor={"assessmentCode"}>Assessment Code:</label>
				<input className={"ins"} type='text' id={"assessmentCode"} placeholder = "Enter the assessment code here."/>

				<label htmlFor={"assessmentTitle"}>Assessment Title:</label>
				<input className={"ins"} type='text' id={"assessmentTitle"} placeholder = "Enter the assessment title here."/>

				<label htmlFor={"assessmentType"}>Assessment Type:</label>
				<input className={"ins"} type='text' id={"assessmentType"} placeholder = "Enter the assessment type here."/>

				<label htmlFor={"assessmentDueDate"}>Assessment Due Date:</label>
				<input className={"ins"} type='date' id={"assessmentDueDate"} />

				<Button variant={"flat"} type={"submit"} onClick={() => update()}>
					Create Assessment
				</Button>

				<Link to={"/module/" + code} style={{ marginTop: "1rem", alignSelf: "center" }}>
					<Button variant={"flat"} type={"button"}>
						Exit Assessment Creation
					</Button>
				</Link>
			</Form>
		);
	} else {
		return (
			<Form
				className={"content assessment-view"}
				style={{
					display: "flex",
					flexDirection: "column",
					justifyContent: "space-between",
				}}
			>
				<h2>Edit Assessment {index} Details for Module {code}</h2>
				<label htmlFor={"assessmentTitle"}>Assessment Title:</label>
				<input className={"ins"} type='text' id={"assessmentTitle"} placeholder = "Enter the assessment title here." defaultValue={assessment[1]} />

				<label htmlFor={"assessmentType"}>Assessment Type:</label>
				<input className={"ins"} type='text' id={"assessmentType"} placeholder = "Enter the assessment type here." defaultValue={assessment[2]} />

				<label htmlFor={"assessmentDueDate"}>Assessment Due Date:</label>
				<input
					className={"ins"}
					type='date'
					id={"assessmentDueDate"}
					defaultValue={assessment[4]}
				/>

				<Button variant={"flat"} type={"submit"} onClick={() => update()}>
					Save Changes
				</Button>

				<Button
					variant={"flat"}
					type={"button"}
					style={{ marginTop: "1rem", backgroundColor: "#ff4d4d", borderColor: "#ff4d4d" }}
					onClick={() => deleteAss()}
				>
					Delete Assessment
				</Button>

				<Link to={"/module/" + code + "/assessment/" + index} style={{ marginTop: "1rem", alignSelf: "center" }}>
					<Button variant={"flat"} type={"button"}>
						Exit Assessment Edit
					</Button>
				</Link>
			</Form>
		);
	}
};

export default AssessmentEdit;
