import { useParams } from "react-router-dom";

const AssessmentEdit = () => {
	const code = useParams().index;

	return (
		<div className={"content assessment-edit"}>
			<h1>Edit Assessment {code}</h1>
		</div>
	);
};

export default AssessmentEdit;