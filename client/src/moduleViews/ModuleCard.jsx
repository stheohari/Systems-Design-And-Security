import React from "react";
import { Card, Button } from "react-bootstrap";
import { ModuleContext } from "../contexts/ModuleContext.jsx";
import { Link } from "react-router-dom";

// card component for displaying module information on home view
const ModuleCard = ({ client, user }) => {
	/**
	 * Card component that displays module information on home view. 
	 * 
	 * @param {Array} module - Contains the module retrieved using the module code.
	 * 
	 */
	const code = window.location.pathname.split("/")[2];
	const module = React.useContext(ModuleContext).find((mod) => mod[0] === code);

	return (
		<Card
			className={"card"}
			style={{
				width: "25vw",
				height: "auto",
				marginBottom: "1rem",
				padding: "1%",
				display: "flex",
				flexDirection: "column",
				justifyContent: "space-between",
			}}
		>
			<h2 className={"card-title"}>{module[0] + " " + module[1]}</h2>
			<p className={"card-text"}>{module[2] + ", " + module[3]}</p>

			<Link to={"module/" + module[0]} style={{ alignSelf: "center" }}>
				<Button variant={"flat"}>View</Button>
			</Link>
			<Link
				to={"module/" + module[0] + "/edit"}
				style={{ alignSelf: "center", marginTop: "0.5rem" }}
			>
				<Button variant={"flat"}>Edit</Button>
			</Link>
		</Card>
	);
};

export default ModuleCard;
