import { useContext } from "react";
import { ModuleContext, ModuleDispatchContext } from "../contexts/ModuleContext.jsx";
import { Form, Button } from "react-bootstrap";
import { Link } from "react-router-dom";
const ModuleEdit = () => {
	/**
	 * This contains the edit and add views for modules. 
	 * 
	 * @param {Array} modules - This contains all the modules. 
	 * @param {Function} dispatch - This contains the function to update modules.
	 * @param {Function} update - This function dispatches adding or editing a module.
	 */
	const modules = useContext(ModuleContext);
	const dispatch = useContext(ModuleDispatchContext);
	const isNew = window.location.pathname.includes("add");

	const update = () => {
		if (isNew) {
			dispatch(modules, {
				type: "ADD_MODULE",
				payload: {
					code: document.getElementById("moduleCode")?.value,
					title: document.getElementById("moduleTitle")?.value,
					leadId: document.getElementById("moduleLeadId")?.value,
					moderators: document.getElementById("moderators")?.value,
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
				<input className={"ins"} type='text' id={"moduleCode"} placeholder = "Enter the module code here."/>

				<label htmlFor={"moduleTitle"}>Module Title:</label>
				<input className={"ins"} type='text' id={"moduleTitle"} placeholder = "Enter the module title here."/>

				<label htmlFor={"moduleLeadId"}>Module Lead ID:</label>
				<input className={"ins"} type='text' id={"moduleLeadId"} placeholder = "Enter the module lead ID."/>

				<label htmlFor={"moderators"}>Module Moderator ID(s):</label>
				<textarea className={"ins"} id={"moderators"} placeholder = "Enter the module moderator ID's here." rows={5} />

				<Button variant={"flat"} type={"submit"} onClick={() => update()}>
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
				<input className={"ins"} type='text' id={"moduleTitle"} placeholder = "Enter the module title here." defaultValue={module[1]} />

				<label htmlFor={"moduleLeadId"}>Module Lead ID:</label>
				<input className={"ins"} type='text' id={"moduleLeadId"} placeholder = "Enter the module lead ID." defaultValue={module[2]} />

				<label htmlFor={"moderators"}>Module Moderator ID(s):</label>
				<textarea className={"ins"} id={"moderators"} placeholder = "Enter the module moderator ID's here." defaultValue={module[3]} rows={5} />

				<Button variant={"flat"} type={"submit"} onClick={() => update()}>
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
