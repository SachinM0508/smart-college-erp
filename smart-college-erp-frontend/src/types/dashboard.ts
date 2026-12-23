export interface DashboardSummary {

    totalStudents: number
    totalFaculty: number
    totalEmployees: number
    totalDepartments: number

    presentToday: number
    absentToday: number
    attendanceToday: number | null

    totalFees: number | null
    collectedFees: number | null
    pendingFees: number | null

    upcomingEvents: number

    academicYearId: number | null
    academicYear: string | null

}

export interface UpcomingEvent {

    id: number
    eventName: string
    description: string
    category: string
    venue: string

    startDateTime: string
    endDateTime: string

    status: string

}


export interface TimetableEntry {

    id: number

    studentGroupId: number
    studentGroupName: string
    sectionName: string

    subjectId: number
    subjectCode: string
    subjectName: string

    facultyId: number
    facultyCode: string
    facultyName: string

    academicYearId: number
    academicYear: string

    dayOfWeek: string
    periodNumber: number

    startTime: string
    endTime: string

    room: string | null

}