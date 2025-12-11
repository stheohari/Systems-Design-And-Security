import { useContext } from "react";
import { AssessmentContext } from "../contexts/AssessmentContext.jsx";
import {Button, Card, Form, FormLabel, FormText, Table} from "react-bootstrap";
import { Link } from "react-router-dom";
import InputGroupText from "react-bootstrap/InputGroupText";

const AssessmentView = () => {
	/**
	 * This component lets us view a assessments details. 
	 * 
	 * @param {Array} ass - Contains the assessment that matches the index.
	 * @param {HTMLDialogElement} dialog - dialog element for leaving comments. 
	 * @param {HTMLButtonElement} showButton - This opens the dialog.
	 * @param {HTMLButtonElement} closeButton - This closes the dialog. 
	 * @param {string} assessmentDesc - the description of the assessment.
	 * 
	 */
	const assessments = useContext(AssessmentContext)
	// const user = useContext(UserContext)

	const pathParts = window.location.pathname.split("/");
	const code = pathParts[2];
	const index = pathParts[4];
	const ass = assessments.filter((assess) => assess[0] === index);
	const assessment = ass[0];

	const dialog = document.querySelector("dialog");
	const showButton = document.querySelector("td button");
	const closeButton = document.querySelector("dialog button");
	console.log(dialog, showButton, closeButton)

	if (showButton) {
		showButton.addEventListener("click", () => {
			dialog.showModal();
		});
	}

	if (closeButton) {
		closeButton.addEventListener("click", () => {
			dialog.close();
		});
	}
	const assessmentDesc = assessment[0]
		? `${assessment[0]} ${assessment[2]} is a ${assessment[3]} assessment due on ${assessment[4]}.`
		: "Assessment not found.";

	return (
		<div className={"content assessment-view"} style={{ display: "flex", flexDirection: "column" }}>
			<h1>{assessment[0] ? assessment[0] + " (" + assessment[1] + ")" : "Assessment not found"}</h1>
			<Card>
				<Button
					variant={"flat"}
					href={`./${index}/edit`}
					style={{ alignSelf: "flex-end" }}
				>
					Edit Assessment Details
				</Button>

				<p style={{ margin: "1rem", fontSize: "1.2rem" }}>{assessmentDesc}</p>

				<Table style={{ margin: "1rem" }} striped>
					<thead>
					<tr>
						<th>Assessment ID</th>
						<th>Module</th>
						<th>Assessment</th>
						<th>Type</th>
						<th>Due Date</th>
						<th>Status</th>
						{/*	if (user.role == "checker") { */}
						<th></th>
						{/*	} */}
					</tr>
					</thead>
					<tbody>
						<tr>
							<td>{assessment[0]}</td>
							<td>{assessment[1]}</td>
							<td>{assessment[2]}</td>
							<td>{assessment[3]}</td>
							<td>{assessment[4]}</td>
							<td>{assessment[5]}</td>
							{ /*(user.role == "checker") && */ (
								<td>
									<Button id={"showButton"} popoverTarget={"comment-box"} variant={"flat"} type={"button"}>
										Leave Comment
									</Button>
								</td>
							)}
						</tr>
					</tbody>
				</Table>

				<Form id={"comment-box"} className={"content assessment-view"} popover={"auto"}>
					<FormLabel for={"comment-txt"} column={"lg"}>Comment:</FormLabel>

					<input id={"comment-txt"} className={"ins"} type={'text'} placeholder={"Leave comment here"}></input>

					<Button id={"comment-submit"} variant={"flat"} type={"submit"}>
						Submit
					</Button>
				</Form>
			</Card>

			<Card id={"comments"}>
				<h1>Comments for this Assessment:</h1>
				<Table striped>
					<thead>
					<tr>
						<td style={{width: "80%"}}>Comment</td>
						<td>Left by</td>
					</tr>
					</thead>

					<tbody>
					<tr>
						<td>I don't like it smelly like mouldy porridge</td>
						<td>Mamma Mia</td>
					</tr>
					<tr>
						<td>I like it taste nice like fish and chips</td>
						<td>Boris Johnson</td>
					</tr>
					</tbody>
				</Table>
			</Card>


			<Link to={"/module/" + code} style={{ margin: "1rem", alignSelf: "center" }}>
				<Button variant={"flat"}>Exit Assessment View</Button>
			</Link>
		</div>
	);
};

export default AssessmentView;
