import { useRef, useState } from "react";
import { Alert, Button, Card, Form, Table } from "react-bootstrap";
import { Link } from "react-router-dom";

const CsvUpload = ({ client }) => {
    const fileRef = useRef(null);
    const [result, setResult] = useState(null);
    const [hasError, setHasError] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");
    const [isLoading, setIsLoading] = useState(false);

    const submitHandler = (e) => {
        e.preventDefault();
        setHasError(false);
        setErrorMessage("");
        setResult(null);

        const file = fileRef.current.files[0];
        if (!file) {
            setHasError(true);
            setErrorMessage("Please select a CSV file");
            return;
        }

        if (!file.name.toLowerCase().endsWith(".csv")) {
            setHasError(true);
            setErrorMessage("File must be a .csv file");
            return;
        }

        const formData = new FormData();
        formData.append("csv", file);

        setIsLoading(true);
        client.importModules(formData)
            .then((response) => {
                setResult(response.data);
                setIsLoading(false);
                if (fileRef.current) {
                    fileRef.current.value = "";
                }
            })
            .catch((error) => {
                setHasError(true);
                setErrorMessage(error.response?.data?.message || "Upload failed");
                setIsLoading(false);
            });
    };

    return (
        <div className={"content"} style={{ display: "flex", flexDirection: "column" }}>
            <h1>Import Modules from CSV</h1>

            <Card style={{ padding: "1rem", marginBottom: "1rem" }}>
                <p style={{ margin: "0.5rem", fontSize: "1rem" }}>
                    <strong>CSV Format:</strong><br />
                    Module Code, Module Title, Module Lead Email, Staff Emails, Assessment Type, Assessment Title, ...
                </p>
                <p style={{ margin: "0.5rem", fontSize: "0.9rem", fontStyle: "italic" }}>
                    Example: COM2008, Systems Design, lead@sheffield.ac.uk, "staff1@sheffield.ac.uk,staff2@sheffield.ac.uk", exam, Final Exam, cw, Coursework 1
                </p>
            </Card>

            {hasError && (
                <Alert variant={"danger"}>
                    {errorMessage}
                </Alert>
            )}

            <Form onSubmit={submitHandler}>
                <Form.Group controlId={"csv"}>
                    <Form.Label column={true}>CSV File</Form.Label>
                    <Form.Control ref={fileRef} type={"file"} accept={".csv"} />
                </Form.Group>
                <div style={{ marginTop: "1rem" }}>
                    <Button variant={"flat"} type={"submit"} disabled={isLoading}>
                        {isLoading ? "Uploading..." : "Upload"}
                    </Button>
                    <Link to={"/"} style={{ marginLeft: "1rem" }}>
                        <Button variant={"flat"}>Cancel</Button>
                    </Link>
                </div>
            </Form>

            {result && (
                <Card style={{ marginTop: "1rem", padding: "1rem" }}>
                    <Alert variant={result.errors.length === 0 ? "success" : "warning"}>
                        <strong>Import Complete</strong><br />
                        Total Processed: {result.totalProcessed}<br />
                        Successfully Created: {result.successCount}<br />
                        Errors: {result.errors.length}
                    </Alert>

                    {result.createdModules.length > 0 && (
                        <>
                            <h5>Created Modules:</h5>
                            <Table striped style={{ marginBottom: "1rem" }}>
                                <thead>
                                    <tr>
                                        <th>Module Code</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {result.createdModules.map((code, index) => (
                                        <tr key={index}>
                                            <td>{code}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </Table>
                        </>
                    )}

                    {result.errors.length > 0 && (
                        <>
                            <h5>Errors:</h5>
                            <Table striped>
                                <thead>
                                    <tr>
                                        <th>Error Details</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {result.errors.map((error, index) => (
                                        <tr key={index}>
                                            <td style={{ color: "red" }}>{error}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </Table>
                        </>
                    )}
                </Card>
            )}
        </div>
    );
};

export default CsvUpload;
