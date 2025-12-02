import { useContext } from "react";
import { ModuleContext } from "./contexts/ModuleContext.jsx";
import { Button, Card, Table } from "react-bootstrap";
import { useParams } from "react-router-dom";

const ModuleView = () => {
	const code = useParams().code;
	// const user = useContext(UserContext)
	const module = useContext(ModuleContext).find((mod) => mod[0] === code);

	const moduleDesc = module[1] + " led by " + module[2] + ", moderated by " + module[3] + ".";

	return (
		<div className={"content module-view"}>
			<h1>{module[1] ? module[0] + " " + module[1] : "Module not found"}</h1>
			<Card>
				<Button variant={"flat"} href={`./${code}/edit`} style={{ alignSelf: "flex-end" }}>
					Edit Module Details
				</Button>

				<p style={{ margin: "1rem", fontSize: "1.2rem" }}>{moduleDesc}</p>

				<Table style={{ margin: "1rem" }} striped>
					<thead>
						<tr>
							<th>Assessment</th>
							<th>Type</th>
							<th>Status</th>
							<th>Due Date</th>
							<th></th>
						</tr>
					</thead>
					<tbody>
						{module[4].map((assessment, index) => (
							<tr key={index}>
								<td>{assessment}</td>
								<td>{"type"}</td>
								<td>{"status"}</td>
								<td>{"due"}</td>
								<td style={{ width: "15rem" }}>
									<Button variant={"flat"} href={`./${code}/assessment/${index}`}>
										View
									</Button>
									<Button
										variant={"flat"}
										href={`./${code}/assessment/${index}/edit`}
										style={{ marginLeft: "1rem" }}
										isNew={false}
									>
										Edit
									</Button>
								</td>
							</tr>
						))}
					</tbody>
				</Table>
			</Card>
		</div>
	);
};

export default ModuleView;
