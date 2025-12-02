import { useState, useContext } from "react";
import { ModuleContext } from "./contexts/ModuleContext";
import { Alert, Button, Form } from "react-bootstrap";
import { useNavigate } from "react-router-dom";

const AddModule = ({client}) => {
    const modules = useContext(ModuleContext);

    const [moduleCode, setModuleCode] = useState("");
    const [moduleTitle, setModuleTitle] = useState("");
    const [moduleLead, setModuleLead] = useState("");
    const [moderator, setModerator] = useState("");

    const [hasError, setHasError] = useState(false);
    const nav = useNavigate();

    const submitHandler = (e) => {
        e.preventDefault();
        setHasError(false);

        const moduleData = {
            code: moduleCode,
            title: moduleTitle,
            leadId: Number(moduleLead),
            moderatorId: Number(moderator),
        };

        client.addModule(moduleData)
            .then((response) => {
                setModuleCode("");
                setModuleTitle("");
                setModuleLead("");
                setModerator("");

                nav("/");
            })
        
            .catch(() => setHasError(true));
        

    }

    return (
        <Form className = "content" onSubmit={submitHandler}>
            <h1>Add Module</h1>
            {hasError && (
                <Alert variant = "danger">
                    Addition of module has failed. Ensure all fields are filled in. 
                </Alert>
            )}
            <Form.Group controlId = "moduleCode">
                <Form.Label column={true}>Module Code</Form.Label>
                <Form.Control
                   type = "text"
                   value={moduleCode}
                   placeholder= "Enter module code."
                   onChange = {(e) => setModuleCode(e.target.value)}
                />
            </Form.Group>
            <Form.Group controlId = "moduleTitle">
                <Form.Label column={true}>Module Title</Form.Label>
                <Form.Control
                   type = "text"
                   value={moduleTitle}
                   placeholder= "Enter module title."
                   onChange = {(e) => setModuleTitle(e.target.value)}
                />
            </Form.Group>
            <Form.Group controlId = "moduleLead">
                <Form.Label column={true}>Module Lead</Form.Label>
                <Form.Control
                   type = "text"
                   value={moduleLead}
                   placeholder= "Enter module lead's id."
                   onChange = {(e) => setModuleLead(e.target.value)}
                />
            </Form.Group>
            <Form.Group controlId = "moderator">
                <Form.Label column={true}>Moderator</Form.Label>
                <Form.Control
                   type = "text"
                   value={moderator}
                   placeholder= "Enter moderator's id."
                   onChange = {(e) => setModerator(e.target.value)}
                />
            </Form.Group>
            <Button className="mt-2" variant="flat" type="submit">
				Submit
			</Button>
        </Form>

    );

}

export default AddModule;