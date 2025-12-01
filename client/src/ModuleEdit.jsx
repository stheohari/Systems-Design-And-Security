import { useContext } from "react";
import { ModuleContext } from "./contexts/ModuleContext";
import { Form, Button } from "react-bootstrap";
import { Link } from "react-router-dom";

const ModuleEdit = () => {
	const module = useContext(ModuleContext).find(
		(mod) => mod[0] === window.location.pathname.split("/")[2]
	);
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
			<h2>Edit Module Details</h2>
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

			<Button variant={"flat"} type={"submit"}>
				Save Changes
			</Button>

			<Link to={"/module/" + code} style={{ marginTop: "1rem", alignSelf: "center" }}>
				<Button variant={"flat"} type={"button"}>
					Exit Module Edit
				</Button>
			</Link>
		</Form>
	);
};

export default ModuleEdit;
