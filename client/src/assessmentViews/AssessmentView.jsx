import { useContext } from "react";
import { AssessmentContext } from "../contexts/AssessmentContext.jsx";
import { Button, Card, Table } from "react-bootstrap";
import { Link } from "react-router-dom";

const AssessmentView = () => {
	const assessments = useContext(AssessmentContext)
	// const user = useContext(UserContext)

	const pathParts = window.location.pathname.split("/");
	const code = pathParts[2];
	const index = pathParts[4];
	const ass = assessments.filter((assess) => assess[0] === index);
	const assessment = ass[0];
	console.log(assessment);

	const assessmentDesc = assessment[0]
		? `${assessment[0]} ${assessment[2]} is a ${assessment[3]} assessment due on ${assessment[4]}.`
		: "Assessment not found.";

	return (
		<div className={"content assessment-view"} style={{ display: "flex", flexDirection: "column" }}>
			<h1>{assessment[0] ? assessment[0] + " " + assessment[1] : "Assessment not found"}</h1>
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
