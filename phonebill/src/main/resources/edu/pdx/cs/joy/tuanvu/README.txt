This is a README file!

name: Tuan Vu
description: This project simulate how calls made by a customer is reported and displayed with options to match the specific need of the user

usage: java-jar target/phonebill-1.0.0.jar [options] <args>
    args are (in this order):
        customer                    Person whose phone bill we’re modeling
        callerNumber                Phone number of caller
        calleeNumber                Phone number of person who was called
        begin                       Date and time call began (24-hour time)
        end                         Date and time call ended (24-hour time)
    options are (options may appear in any order):
        -dbFile file                Location of relational database file
        -textFile file              Where to read/write the phone bill
        -pretty file                Pretty print the phone bill to a text file or standard out (file-)
        -print                      Prints a description of the new phone call
        -README                     Prints a README for this project and exits
    Date and time should be in the format: mm/dd/yyyy hh:mm
    Number should be in the format: nnn-nnn-nnnn where n are the number 0-9
    You can not specify both -dbFile and -textFile

For class Converter: java-cp target/phonebill-1.0.0.jar edu.pdx.cs.joy.<login-id>.Converter args are (in this order):
    textFile                        The name of the text file to convert
    dbFile                          The name of the file containing the database