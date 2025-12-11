import React from "react";
import {Card, Form} from "react-bootstrap";

export default function Help() {
    /**
     * This page contains information on how to submit a query, and a form for 
     * help request. 
     */
    return (
        <div className={"content"}>
            <h1>Help</h1>
            <Card
                style={{
                    height: "auto", 
                    marginBottom: "1rem", 
                    padding: "1%", 
                    display: "flex",
                    flexDirection: "column"
                }}
            >
                <h2 className="card-title">Our Mission</h2>
                <div>
                    <br />
                    <p className="card-text">We aim for this page to provide users with all the 
                        guidance they need to manage and track their modules and assessments 
                        effectively.</p>
                    <p>In the following form you can first provide your full name and email address, 
                        allowing us to contact you. This is followed by an input box that enables 
                        you to enter details about the problems you may be facing with any aspect 
                        of the software. If you have any queries, be sure to submit a form using 
                        the boxes below.
                    </p>
                </div>
            </Card>
            <div style={{display: "flex", justifyContent: "center"}}>
                <Card style={{width: "fit-content", padding: "2%", display: "flex", flexDirection: "column"}}>
                    <h2 className="card-title">Submit a help request</h2>

                    <HelpForm />

                </Card>
            </div>
        </div>
    )
}

function HelpForm() {
    const [formData, setFormData] = React.useState({
        name: "",
        email: "",
        message: "",
    });

    const handleChange = (e) => {
        setFormData({...formData, [e.target.name]: e.target.value,
        });
    };

    const handleSubmit = (e) => {
        e.preventDefault();

        setFormData({
            name: "",
            email: "",
            message: "",
        });

        alert("Your request has been submitted!");
        alert("Not actually though");
    };

    return (
        <Form onSubmit={handleSubmit} className={"centerer"}>
            <div>
                <label>Name: </label>
                <input 
                    type = "text"
                    name = "name"
                    className={"ins"}
                    style={{marginLeft: "1vw"}}
                    value = {formData.name}
                    onChange = {handleChange}
                    placeholder = "Enter your name here"
                />
            </div>
            <br />

            <div>
                <label>Email: </label>
                <input
                    type = "email"
                    name = "email"
                    className={"ins"}
                    style={{marginLeft: "1vw"}}
                    value = {formData.email}
                    onChange = {handleChange}
                    placeholder="Enter your email here"
                />
            </div>
            <br />

            <label>Request: </label>
            <div
                style={{
                    width: "90%",
                    resize: "both"
                }}
            >
                <textarea 
                    id = "helpRequest"
                    name = "message"
                    className={"ins"}
                    style={{marginTop: "1vh"}}
                    value = {formData.message}
                    onChange = {handleChange}
                    rows = "5"
                    cols = "100"
                    maxLength= "200"
                    placeholder = "Provide details of your help request here"
                />
            </div>
            <br />

            <button
                type = "submit"
                class="btn btn-flat"
            >
                Submit
            </button>
        </Form>
    );
}
