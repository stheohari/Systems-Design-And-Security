import { useContext } from "react";
import { ModuleContext } from "../contexts/ModuleContext.jsx";
import { Button, Card, Table } from "react-bootstrap";
import { useParams, Link } from "react-router-dom";

const ModuleView = () => {
	/**
	 * This contains the code for the module view 
	 * 
	 * @param {string} code - This gets the module code. 
	 * @param {Array} module - This gets the module by matching the module code. 
	 * @param {string} moduleDesc - This string contains information on the module including the,
	 * title, module lead and moderators. 
	 */
	const code = useParams().code;
	// const user = useContext(UserContext)
	const module = useContext(ModuleContext).find((mod) => mod[0] === code);
	console.log(module[4]);

	const moduleDesc = module[1] + " led by " + module[2] + ", moderated by " + module[3] + ".";

	return (
		<div className={"content module-view"} style={{ display: "flex", flexDirection: "column" }}>
			<h1>{module[1] ? module[0] + " " + module[1] : "Module not found"}</h1>
			<Card>
				<Button
					variant={"flat"}
					href={`./${code}/edit`}
					style={{ alignSelf: "flex-end" }}
					isNew={false}
				>
					Edit Module Details
				</Button>

				<p style={{ margin: "1rem", fontSize: "1.2rem" }}>{moduleDesc}</p>

				<Table style={{ margin: "1rem" }} striped>
					<thead>
						<tr>
							<th>Assessment ID</th>
							<th>Module</th>
							<th>Assessment</th>
							<th>Type</th>
							<th>Due Date</th>
							<th>Status</th>
							<th></th>
						</tr>
					</thead>
					<tbody>
						{module[4]?.map((assessment) => (
							<tr key={assessment[0]}>
								<td>{assessment[0]}</td>
								<td>{assessment[1]}</td>
								<td>{assessment[2]}</td>
								<td>{assessment[3]}</td>
								<td>{assessment[4]}</td>
								<td>{assessment[5]}</td>
								<td style={{ width: "15rem" }}>
									<Button variant={"flat"} href={`./${code}/assessment/${assessment[0]}`}>
										View
									</Button>
									<Button
										variant={"flat"}
										href={`./${code}/assessment/${assessment[0]}/edit`}
										style={{ marginLeft: "1rem" }}
									>
										Edit
									</Button>
								</td>
							</tr>
						))}
						<tr>
							<td colSpan={7} style={{ textAlign: "left" }}>
								<Button variant={"flat"} href={`./${code}/assessment/add`}>
									Add New Assessment
								</Button>
							</td>
						</tr>
					</tbody>
				</Table>
			</Card>

			<Link to={"/"} style={{ margin: "1rem", alignSelf: "center" }}>
				<Button variant={"flat"}>Exit Module View</Button>
			</Link>
		</div>
	);
};

export default ModuleView;
