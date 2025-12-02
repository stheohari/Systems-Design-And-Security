import { useContext } from "react";
import { ModuleContext, ModuleDispatchContext } from "./contexts/ModuleContext";
import { Form, Button } from "react-bootstrap";
import { Link } from "react-router-dom";

const ModuleEdit = ({ isNew }) => {
	const modules = useContext(ModuleContext);
	const dispatch = useContext(ModuleDispatchContext);
	const update = () => {
		if (isNew) {
			dispatch(modules, {
				type: "ADD_MODULE",
				payload: {
					code: document.getElementById("moduleCode")?.value,
					title: document.getElementById("moduleTitle")?.value,
					leadId: document.getElementById("moduleLeadId")?.value,
					moderators: document.getElementById("moderators")?.value,
					assessments: document.getElementById("assessments")?.value,
				},
			});
		} else {
			const module = modules.find((mod) => mod[0] === window.location.pathname.split("/")[2]);
			const code = module[0];
			dispatch(modules, {
				type: "EDIT_MODULE",
				payload: {
					code: code,
					title: document.getElementById("moduleTitle")?.value || module[1],
					leadId: document.getElementById("moduleLeadId")?.value || module[2],
					moderators: document.getElementById("moderators")?.value || module[3],
					assessments: document.getElementById("assessments")?.value || module[4],
				},
			});
		}
	};

	if (isNew) {
		return (
			<Form
				className={"content module-view"}
				style={{
					display: "flex",
					flexDirection: "column",
					justifyContent: "space-between",
				}}
			>
				<h2>Add New Module</h2>
				<label htmlFor={"moduleCode"}>Module Code:</label>
				<input className={"ins"} type='text' id={"moduleCode"} />

				<label htmlFor={"moduleTitle"}>Module Title:</label>
				<input className={"ins"} type='text' id={"moduleTitle"} />

				<label htmlFor={"moduleLeadId"}>Module Lead ID:</label>
				<input className={"ins"} type='text' id={"moduleLeadId"} />

				<label htmlFor={"moderators"}>Module Moderator ID(s):</label>
				<textarea className={"ins"} id={"moderators"} rows={5} />

				<label htmlFor={"assessments"}>Assessments:</label>
				<textarea className={"ins"} id={"assessments"} rows={5} />

				<Button variant={"flat"} type={"submit"} onClick={update()}>
					Create Module
				</Button>

				<Link to={"/"} style={{ marginTop: "1rem", alignSelf: "center" }}>
					<Button variant={"flat"} type={"button"}>
						Exit Module Creation
					</Button>
				</Link>
			</Form>
		);
	} else {
		const module = modules.find((mod) => mod[0] === window.location.pathname.split("/")[2]);
		const code = module[0];

		return (
			<Form
				className={"content module-view"}
				style={{
					display: "flex",
					flexDirection: "column",
					justifyContent: "space-between",
				}}
			>
				<h2>Edit Module {code} Details</h2>
				<label htmlFor={"moduleTitle"}>Module Title:</label>
				<input className={"ins"} type='text' id={"moduleTitle"} defaultValue={module[1]} />

				<label htmlFor={"moduleLeadId"}>Module Lead ID:</label>
				<input className={"ins"} type='text' id={"moduleLeadId"} defaultValue={module[2]} />

				<label htmlFor={"moderators"}>Module Moderator ID(s):</label>
				<textarea className={"ins"} id={"moderators"} defaultValue={module[3]} rows={5} />

				<label htmlFor={"assessments"}>Assessments:</label>
				<textarea
					className={"ins"}
					id={"assessments"}
					defaultValue={module[4].map((a) => a).join("\n")}
					rows={5}
				/>

				<Button variant={"flat"} type={"submit"} onClick={update()}>
					Save Changes
				</Button>

				<Link to={"/module/" + code} style={{ marginTop: "1rem", alignSelf: "center" }}>
					<Button variant={"flat"} type={"button"}>
						Exit Module Edit
					</Button>
				</Link>
			</Form>
		);
	}
};

export default ModuleEdit;
