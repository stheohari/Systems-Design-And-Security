import { Link } from "react-router-dom";
import { Card } from "react-bootstrap";

const NotFound = () => {
	/**
	 * This page contains the code for when a page can't be found, a default error page. 
	 */
	return (
		<Card className={"content"}>
			<h1 className={"card-title"}>
				The page you're looking for page couldn't be found - where did you put it last?
			</h1>
			<p className={"card-body"}>
				Click <Link to={"/"}>here</Link> to go home
			</p>
		</Card>
	);
};

export default NotFound;
